import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import javax.sql.DataSource;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;

/**
 * 写法 A（反例）：自调用插入不回滚；对照外部代理调用会回滚。 测试方法自身没有测试事务，避免掩盖故障。
 * 
 * Ex04ATest
 */
public class Ex04ATest {
    public static class Service {
        final JdbcTemplate db;

        Service(JdbcTemplate db) {
            this.db = db;
        }

        public void outer() {
            inner();
        }

        @Transactional
        public void inner() {
            db.update("insert into orders values(1)");
            throw new IllegalStateException("fail");
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableTransactionManagement(proxyTargetClass = true)
    static class Config {
        @Bean
        DataSource ds() {
            var d = new JdbcDataSource();
            d.setURL("jdbc:h2:mem:ex04a;DB_CLOSE_DELAY=-1");
            return d;
        }

        @Bean
        JdbcTemplate db(DataSource d) {
            return new JdbcTemplate(d);
        }

        @Bean
        DataSourceTransactionManager tx(DataSource d) {
            return new DataSourceTransactionManager(d);
        }

        @Bean
        Service service(JdbcTemplate db) {
            return new Service(db);
        }
    }

    @Test
    void selfCallVersusProxy() {
        try (var c = new AnnotationConfigApplicationContext(Config.class)) {
            var db = c.getBean(JdbcTemplate.class);
            db.execute("create table orders(id int)");
            var s = c.getBean(Service.class);
            assertThrows(IllegalStateException.class, s::outer);
            assertThat(db.queryForObject("select count(*) from orders", Integer.class)).isEqualTo(1);
            db.update("delete from orders");
            assertThrows(IllegalStateException.class, s::inner);
            assertThat(db.queryForObject("select count(*) from orders", Integer.class)).isZero();

        }

    }
}
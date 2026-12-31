import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 写法 B：REQUIRES_NEW 审计独立提交，外层回滚不撤销它。 用模板明确边界；等价注解写法需要不同 Bean 间的代理调用。
 * 
 * Ex04BTest
 */
public class Ex04BTest {
    @Test
    void independentCommit() {
        var ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:ex04b;DB_CLOSE_DELAY=-1");
        var db = new JdbcTemplate(ds);
        db.execute("create table audit(id int)");
        var tm = new DataSourceTransactionManager(ds);
        var outer = new TransactionTemplate(tm);
        var inner = new TransactionTemplate(tm);
        inner.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        assertThrows(IllegalStateException.class, () -> outer.executeWithoutResult(s -> {
            inner.executeWithoutResult(n -> db.update("insert into audit values(1)"));
            throw new IllegalStateException("outer failed");
        }));
        assertThat(db.queryForObject("select count(*) from audit", Integer.class)).isEqualTo(1);

    }

}
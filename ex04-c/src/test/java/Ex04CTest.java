import static org.assertj.core.api.Assertions.assertThat;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 写法 C：NESTED 使用 JDBC savepoint，只撤销内层写入。
 * 
 * Ex04CTest
 */
public class Ex04CTest {
    @Test
    void savepoint() {
        var ds = new JdbcDataSource();
        ds.setUrl("jdbc:h2:mem:ex04c;DB_CLOSE_DELAY=-1");

        var db = new JdbcTemplate(ds);
        db.execute("create table items(id int)");

        var tm = new DataSourceTransactionManager(ds);
        var outer = new TransactionTemplate(tm);
        var nested = new TransactionTemplate(tm);

        nested.setPropagationBehavior(TransactionDefinition.PROPAGATION_NESTED);
        outer.executeWithoutResult(s -> {
            db.update("insert into items values(1)");
            nested.executeWithoutResult(n -> {
                db.update("insert into items values(2)");
                n.setRollbackOnly();
            });
        });
        assertThat(db.queryForList("select id from items", Integer.class)).containsExactly(1);
    }
}
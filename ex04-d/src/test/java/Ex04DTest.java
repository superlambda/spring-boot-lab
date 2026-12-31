import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 写法 D（反例）：只读标记不是写入权限控制，同时观察隔离级别。 H2 接受这里的写入，不代表其他数据库都会接受。
 * 
 * Ex04DTest
 */
public class Ex04DTest {
    @Test
    void readOnlyIsNotAuthorization() {
        var ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:ex04d;DB_CLOSE_DELAY=-1");
        var db = new JdbcTemplate(ds);
        db.execute("create table writes(id int)");
        var tx = new TransactionTemplate(new DataSourceTransactionManager(ds));
        tx.setReadOnly(true);
        tx.setIsolationLevel(TransactionDefinition.ISOLATION_SERIALIZABLE);

        tx.executeWithoutResult(s -> {
            assertThat(TransactionSynchronizationManager.isCurrentTransactionReadOnly()).isTrue();
            assertThat(db.execute((ConnectionCallback<Integer>) Connection::getTransactionIsolation))
                    .isEqualTo(Connection.TRANSACTION_SERIALIZABLE);
            db.update("insert into writes values(1)"); // 默认 manager 不强制 SQL 层只读。
        });
        assertThat(db.queryForObject("select count(*) from writes", Integer.class)).isEqualTo(1);

    }
}
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;

/**
 * 写法 C：多个自动配置互相回退，需要声明定义处理顺序。 不靠文件名字母顺序猜结果。
 * 
 * Ex01CTest
 */
public class Ex01CTest {
    record Port(String name) {
    }

    @AutoConfiguration
    static class Preferred {
        @Bean
        @ConditionalOnMissingBean(Port.class)
        Port preferred() {
            return new Port("preferred");
        }
    }

    @AutoConfiguration(after = Preferred.class)
    static class Fallback {
        @Bean
        @ConditionalOnMissingBean(Port.class)
        Port fallback() {
            return new Port("fallback");
        }
    }

    @Test
    void orderedDefinitions() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(Fallback.class, Preferred.class))
                .run(c -> Assertions.assertThat(c.getBean(Port.class).name()).isEqualTo("preferred"));
    }

}
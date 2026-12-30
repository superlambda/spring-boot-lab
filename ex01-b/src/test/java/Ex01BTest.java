import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.assertj.core.api.Assertions;

/**
 * 写法 B：用户提供同类型 Bean，默认实现回退。 这不是开启同名 Bean 覆盖。
 * 
 * Ex01BTest
 */
public class Ex01BTest {
    record Port(String name) {
    }

    @AutoConfiguration
    static class Defaults {
        @Bean
        @ConditionalOnMissingBean(Port.class)
        Port fallback() {
            return new Port("default");
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class User {
        @Bean
        Port custom() {
            return new Port("user");
        }
    }

    @Test
    void backOff() {
        new ApplicationContextRunner().withUserConfiguration(User.class)
                .withConfiguration(AutoConfigurations.of(Defaults.class)).run(c -> {
                    Assertions.assertThat(c).hasSingleBean(Port.class);
                    Assertions.assertThat(c.getBean(Port.class).name()).isEqualTo("user");
                });
    }

}
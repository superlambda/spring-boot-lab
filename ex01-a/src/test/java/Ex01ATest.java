import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;

/**
 * 写法 A：条件成立才注册默认 Bean。 公共底座，无额外依赖。
 * 
 * Ex01ATest
 */
public class Ex01ATest {
	record Port(String name) {
	}

	@AutoConfiguration
	static class Defaults {
		@Bean
		@ConditionalOnMissingBean(Port.class)
		@ConditionalOnProperty(name = "acme.enabled", havingValue = "true")
		Port port() {
			return new Port("default");
		}
	}

	@Test
	void conditional() {
		var runner = new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(Defaults.class));
		runner.run(c -> Assertions.assertThat(c).doesNotHaveBean(Port.class));
		runner.withPropertyValues("acme.enabled=true")
				.run(c -> Assertions.assertThat(c.getBean(Port.class).name()).isEqualTo("default"));
	}
}


import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;
import org.assertj.core.api.Assertions;

/**
 * 写法 D：通过 imports 文件发现，而不是手动塞入 runner。 同一个工程必须保存下面两个文件；该资源只出现在 ex01-d。
 * Ex01DTest
 */
public class Ex01DTest {
    public record Port(String name) {
    }

    @AutoConfiguration
    public static class Acme {
        @Bean
        Port port() {
            return new Port("imports");
        }
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    public static class App {
    }

    @Test
    void discovery() {
        try (var c = new SpringApplicationBuilder(App.class)
                .properties("spring.main.web-application-type=none", "spring.main.banner-mode=off").run()) {
            Assertions.assertThat(c.getBean(Port.class).name()).isEqualTo("imports");
        }
    }
}
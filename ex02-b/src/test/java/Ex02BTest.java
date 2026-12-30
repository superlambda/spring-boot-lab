import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

/**
 * 写法 B：用 provider 按次取得 prototype，并由调用者管理释放。 示例对象没有外部资源，断言只验证实例身份。
 * 
 * Ex02BTest
 */
public class Ex02BTest {
    static class Job {
    }

    static class Worker {
        final ObjectProvider<Job> jobs;

        Worker(ObjectProvider<Job> jobs) {
            this.jobs = jobs;
        }

        Job next() {
            return jobs.getObject();
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class Config {
        @Bean
        @Scope("prototype")
        Job job() {
            return new Job();
        }

        @Bean
        Worker worker(ObjectProvider<Job> jobs) {
            return new Worker(jobs);
        }
    }

    @Test
    void perUse() {
        try (var c = new AnnotationConfigApplicationContext(Config.class)) {
            var worker = c.getBean(Worker.class);
            assertThat(worker.next()).isNotSameAs(worker.next());

        }
    }
}
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 写法 A：单例生命周期，静态注册后处理器。 公共底座即可。
 * 
 * Ex02ATest
 */
public class Ex02ATest {
    static final List<String> events = new ArrayList<>();

    static class Item implements InitializingBean, DisposableBean {
        public void afterPropertiesSet() {
            events.add("init");
        }

        public void destroy() {
            events.add("destroy");
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class Config {
        @Bean
        Item item() {
            return new Item();
        }

        @Bean
        static BeanPostProcessor processor() {
            return new BeanPostProcessor() {
                public Object postProcessBeforeInitialization(Object b, String n) {
                    if (b instanceof Item) {
                        events.add("before");
                    }
                    return b;
                }

                public Object postProcessAfterInitialization(Object b, String n) {
                    if (b instanceof Item) {
                        events.add("after");
                    }
                    return b;
                }
            };
        }
    }

    @Test
    void lifecycle() {
        events.clear();
        try (var c = new AnnotationConfigApplicationContext(Config.class)) {
            assertThat(c.getBean(Item.class)).isSameAs(c.getBean(Item.class));
            assertThat(events).containsExactly("before", "init", "after");
        }
        assertThat(events).containsExactly("before", "init", "after", "destroy");
    }

}
import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;

import org.aopalliance.intercept.MethodInterceptor;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.aop.support.AopUtils;

/**
 * 写法 B：CGLIB 子类代理，final 方法不能被重写增强。
 * 
 * Ex03BTest
 */
public class Ex03BTest {
    public static class Target {
        public String run() {
            return "ok";
        }

        public final String fixed() {
            return "fixed";
        }
    }

    @Test
    void subclassProxy() {
        var hits = new AtomicInteger();
        var factory = new ProxyFactory(new Target());
        factory.setProxyTargetClass(true);
        factory.addAdvice((MethodInterceptor) invocation -> {
            hits.incrementAndGet();
            return invocation.proceed();
        });

        var proxy = (Target) factory.getProxy();
        assertThat(AopUtils.isCglibProxy(proxy)).isTrue();
        assertThat(proxy.run()).isEqualTo("ok");
        assertThat(proxy.fixed()).isEqualTo("fixed");
        assertThat(hits.get()).isEqualTo(1); // fixed 没有经过 advice。
    }
}
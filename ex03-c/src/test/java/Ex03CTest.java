import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;

import org.aopalliance.intercept.MethodInterceptor;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;

/**
 * 写法 C（反例）：同一目标对象内部调用绕过代理。 断言直接复现切面计数失效。
 * 
 * Ex03CTest
 */
public class Ex03CTest {
    public static class Work {
        public void outer() {
            inner();
        }

        public void inner() {

        }
    }

    @Test
    void selfInvocation() {
        var hits = new AtomicInteger();
        var factory = new ProxyFactory(new Work());
        factory.setProxyTargetClass(true);
        factory.addAdvice((MethodInterceptor) invocation -> {
            if (invocation.getMethod().getName().equals("inner")) {
                hits.incrementAndGet();
            }
            return invocation.proceed();
        });
        var proxy = (Work) factory.getProxy();
        proxy.outer();
        assertThat(hits.get()).isZero();
        proxy.inner();
        assertThat(hits.get()).isEqualTo(1);
    }
}
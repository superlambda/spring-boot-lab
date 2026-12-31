import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;

import org.aopalliance.intercept.MethodInterceptor;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.aop.support.AopUtils;

/**
 * 写法 A：JDK 代理只对接口调用面提供代理身份。 final 目标实现不妨碍接口代理。
 * 
 * Ex03ATest
 */
public class Ex03ATest {
    public interface Api {
        String run();
    }

    public static final class Target implements Api {
        public String run() {
            return "ok";
        }
    }

    @Test
    void interfaceProxy() {
        var hits = new AtomicInteger();
        var factory = new ProxyFactory(new Target());
        factory.setInterfaces(Api.class);
        factory.setProxyTargetClass(false);
        factory.addAdvice((MethodInterceptor) invocation -> {
            hits.incrementAndGet();
            return invocation.proceed();
        });

        Api proxy = (Api) factory.getProxy();
        assertThat(proxy.run()).isEqualTo("ok");
        assertThat(AopUtils.isJdkDynamicProxy(proxy)).isTrue();
        assertThat(proxy).isNotInstanceOf(Target.class);
        assertThat(hits.get()).isEqualTo(1);
    }
}
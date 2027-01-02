import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 写法 B：preHandle 返回 false 会短路，短路者自己的 afterCompletion 不执行。
 * 
 * Ex05BTest
 */
public class Ex05BTest {

    @RestController
    static class Api {
        @GetMapping("/orders")
        String orders() {
            throw new AssertionError("must not run");
        }
    }

    @Test
    void shortCircuit() throws Exception {
        var completions = new AtomicInteger();
        var reject = new HandlerInterceptor() {
            public boolean preHandle(HttpServletRequest q, HttpServletResponse s, Object h) {
                s.setStatus(401);
                return false;
            }

            public void afterCompletion(HttpServletRequest q, HttpServletResponse s, Object h, Exception e) {
                completions.incrementAndGet();
            }
        };
        var mvc = MockMvcBuilders
                .standaloneSetup(new Api())
                .addInterceptors(reject)
                .build();
        mvc.perform(MockMvcRequestBuilders.get("/orders"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        assertThat(completions.get()).isZero(); // 先前成功进入的其他 interceptor 才会被回调。
    }

}
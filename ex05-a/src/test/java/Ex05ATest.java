import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 写法 A：观察 Filter、interceptor、controller 的进入与退出。
 * 
 * Ex05ATest
 */
public class Ex05ATest {
    @RestController
    static class Api {
        final List<String> trace;

        Api(List<String> trace) {
            this.trace = trace;
        }

        @GetMapping("/orders")
        String orders() {
            trace.add("controller");
            return "ok";
        }
    }

    @Test
    void order() throws Exception {
        var trace = new ArrayList<String>();
        Filter f = (req, res, chain) -> {
            trace.add("filter-in");
            try {
                chain.doFilter(req, res);
            } finally {
                trace.add("filter-out");
            }
        };

        var interceptor = new HandlerInterceptor() {
            public boolean preHandle(HttpServletRequest q, HttpServletResponse s, Object h) {
                trace.add("pre");
                return true;
            }

            public void postHandle(HttpServletRequest q, HttpServletResponse s, Object h, ModelAndView m) {
                trace.add("post");
            }

            public void afterCompletion(HttpServletRequest q, HttpServletResponse s, Object h, Exception e) {
                trace.add("after");
            }
        };

        var mvc = MockMvcBuilders
                .standaloneSetup(new Api(trace))
                .addFilters(f)
                .addInterceptors(interceptor)
                .build();
        mvc.perform(MockMvcRequestBuilders.get("/orders"))
                .andExpect(MockMvcResultMatchers.status().isOk());
        assertThat(trace).containsExactly("filter-in", "pre", "controller", "post", "after", "filter-out");
    }
}
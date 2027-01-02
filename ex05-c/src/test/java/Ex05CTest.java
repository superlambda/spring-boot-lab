import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.Filter;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 写法 C：ControllerAdvice 处理 MVC 内异常，不能包住前置 Filter。
 * 
 * Ex05CTest
 */
public class Ex05CTest {

    @RestController
    static class Api {
        @GetMapping("/orders")
        String orders() {
            throw new IllegalArgumentException("bad order");
        }
    }

    @RestControllerAdvice
    static class Advice {
        @ExceptionHandler(IllegalArgumentException.class)
        ResponseEntity<String> bad(IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Test
    void exceptionBoundary() throws Exception {
        var mvc = MockMvcBuilders
                .standaloneSetup(new Api())
                .setControllerAdvice(new Advice())
                .build();
        mvc.perform(get("/orders"))
                .andExpect(status().isBadRequest())
                .andExpect(content()
                        .string("bad order"));
        Filter f = (q, s, chain) -> {
            throw new IllegalArgumentException("filter failure");
        };
        var outside = MockMvcBuilders.standaloneSetup(new Api())
                .setControllerAdvice(new Advice()).addFilters(f).build();
        assertThrows(IllegalArgumentException.class,
                () -> outside.perform(get("/orders")));
    }

}
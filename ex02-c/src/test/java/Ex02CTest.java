import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.BeansException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * 写法 C（反例）：构造器循环没有可提前暴露的实例。 不把打开 circular references 当作架构修复。
 * 
 * Ex02CTest
 */
public class Ex02CTest {
    static class Left {
        Left(Right right) {

        }
    }

    static class Right {
        Right(Left left) {
        }
    }

    @Test
    void constructorCycleFails() {
        try (var c = new AnnotationConfigApplicationContext()) {
            c.register(Left.class, Right.class);
            assertThrows(BeansException.class, c::refresh);
            // 失败发生在依赖解析/实例创建，尚无完整 Left 可以注入 Right。
        }
    }

}
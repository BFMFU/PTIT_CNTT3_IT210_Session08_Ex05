package app.product.session08.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Custom Field-Level Annotation for Date validation
 * 
 * Kiểm tra ngày phải >= hôm nay (có thể bằng hôm nay)
 * Ví dụ hợp lệ: Hôm nay (2026-04-15), Ngày mai (2026-04-16)
 * Ví dụ không hợp lệ: Hôm qua (2026-04-14)
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FutureOrTodayValidator.class)
@Documented
public @interface FutureOrToday {

    String message() default "Ngày khởi hành phải từ hôm nay trở đi";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

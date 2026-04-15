package app.product.session08.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Custom Class-Level Annotation for Date Range validation
 * 
 * Kiểm tra: endDate > startDate
 * Gắn trên CLASS để so sánh 2 field ngày tháng
 * 
 * Ví dụ hợp lệ:
 *   startDate=2026-04-20, endDate=2026-04-25 ✓
 *   startDate=2026-04-20, endDate=2026-04-21 ✓ (ngày kế tiếp)
 * 
 * Ví dụ không hợp lệ:
 *   startDate=2026-04-20, endDate=2026-04-20 ✗ (cùng ngày)
 *   startDate=2026-04-20, endDate=2026-04-15 ✗ (trước ngày khởi hành)
 */
@Target(ElementType.TYPE)  // ← Class-level
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = EndDateAfterStartValidator.class)
@Documented
public @interface EndDateAfterStart {

    String message() default "Ngày kết thúc phải sau ngày khởi hành";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    // Field names (configurable)
    String startDateField() default "startDate";

    String endDateField() default "endDate";
}

package app.product.session08.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Custom Field-Level Annotation for Tour Code validation
 * 
 * Format: VN_##### (5 chữ số) hoặc INT_##### (5 chữ số)
 * Ví dụ hợp lệ: VN_12345, INT_67890
 * Ví dụ không hợp lệ: VN_1234 (4 số), INT_123456 (6 số), WRONG_12345
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidTourCodeValidator.class)
@Documented
public @interface ValidTourCode {

    String message() default "Mã Tour phải bắt đầu bằng VN_ hoặc INT_ theo sau là 5 chữ số (ví dụ: VN_12345)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

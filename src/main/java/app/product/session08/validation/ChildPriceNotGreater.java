package app.product.session08.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Custom Class-Level Annotation for Price validation
 * 
 * Kiểm tra: childPrice <= adultPrice
 * Gắn trên CLASS để so sánh 2 field trong cùng một object
 * 
 * Ví dụ hợp lệ:
 *   adultPrice=2000000, childPrice=1500000 ✓
 *   adultPrice=2000000, childPrice=2000000 ✓ (equal)
 * 
 * Ví dụ không hợp lệ:
 *   adultPrice=2000000, childPrice=2500000 ✗
 */
@Target(ElementType.TYPE)  // ← Class-level
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ChildPriceNotGreaterValidator.class)
@Documented
public @interface ChildPriceNotGreater {

    String message() default "Giá tour cho trẻ em không được vượt quá giá tour cho người lớn";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    // Field names (configurable)
    String adultPriceField() default "adultPrice";

    String childPriceField() default "childPrice";
}

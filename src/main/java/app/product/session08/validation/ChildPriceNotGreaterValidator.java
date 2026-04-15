package app.product.session08.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Field;
import java.math.BigDecimal;

/**
 * Validator for @ChildPriceNotGreater annotation (Class-level validator)
 * 
 * Kiểm tra: childPrice <= adultPrice
 * Sử dụng reflection để lấy giá trị từ các field được cấu hình
 * 
 * Ví dụ:
 *   ✓ adultPrice = 1000000, childPrice = 800000 (child < adult)
 *   ✓ adultPrice = 1000000, childPrice = 1000000 (child = adult)
 *   ✗ adultPrice = 1000000, childPrice = 1200000 (child > adult)
 */
public class ChildPriceNotGreaterValidator implements ConstraintValidator<ChildPriceNotGreater, Object> {

    private String adultPriceField;
    private String childPriceField;

    @Override
    public void initialize(ChildPriceNotGreater constraintAnnotation) {
        this.adultPriceField = constraintAnnotation.adultPriceField();
        this.childPriceField = constraintAnnotation.childPriceField();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        
        // STEP 1: Null handling
        if (value == null) {
            return true;
        }

        try {
            // STEP 2: Extract field values using reflection
            Field adultField = value.getClass().getDeclaredField(this.adultPriceField);
            Field childField = value.getClass().getDeclaredField(this.childPriceField);
            
            adultField.setAccessible(true);
            childField.setAccessible(true);
            
            BigDecimal adultPrice = (BigDecimal) adultField.get(value);
            BigDecimal childPrice = (BigDecimal) childField.get(value);

            // STEP 3: Handle null prices
            if (adultPrice == null || childPrice == null) {
                return true;  // Delegate to @NotNull/@Positive for individual fields
            }

            // STEP 4: Check constraint: childPrice <= adultPrice
            boolean isValid = childPrice.compareTo(adultPrice) <= 0;

            if (!isValid) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                        "Giá vé trẻ em (" + childPrice + ") không được lớn hơn giá vé người lớn (" + adultPrice + ")"
                ).addConstraintViolation();
            }

            return isValid;

        } catch (NoSuchFieldException | IllegalAccessException e) {
            // Field not found or not accessible - let other validators handle it
            return true;
        }
    }
}

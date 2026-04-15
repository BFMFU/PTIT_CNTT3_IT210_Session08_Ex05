package app.product.session08.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;

/**
 * Validator for @FutureOrToday annotation
 * 
 * Kiểm tra: date >= LocalDate.now()
 * Cho phép hôm nay (today) và các ngày trong tương lai
 * 
 * Ví dụ:
 *   ✓ Hôm nay (2026-04-15)
 *   ✓ Ngày mai (2026-04-16)
 *   ✗ Hôm qua (2026-04-14)
 */
public class FutureOrTodayValidator implements ConstraintValidator<FutureOrToday, LocalDate> {

    @Override
    public void initialize(FutureOrToday constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        
        // STEP 1: Null handling (delegate to @NotNull/@NotBlank)
        if (value == null) {
            return true;
        }

        // STEP 2: Check if date is today or in the future
        LocalDate today = LocalDate.now();
        boolean isValid = !value.isBefore(today);  // value >= today

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Ngày khởi hành không được trước hôm nay (hôm nay là " + today + ")"
            ).addConstraintViolation();
        }

        return isValid;
    }
}

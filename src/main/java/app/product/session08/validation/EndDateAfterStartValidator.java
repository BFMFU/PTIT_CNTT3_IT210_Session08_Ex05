package app.product.session08.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Field;
import java.time.LocalDate;

/**
 * Validator for @EndDateAfterStart annotation (Class-level validator)
 * 
 * Kiểm tra: endDate > startDate
 * Sử dụng reflection để lấy giá trị từ các field được cấu hình
 * 
 * Ví dụ:
 *   ✓ startDate = 2026-04-15, endDate = 2026-04-20 (end > start)
 *   ✗ startDate = 2026-04-20, endDate = 2026-04-15 (end < start)
 *   ✗ startDate = 2026-04-15, endDate = 2026-04-15 (end = start)
 */
public class EndDateAfterStartValidator implements ConstraintValidator<EndDateAfterStart, Object> {

    private String startDateField;
    private String endDateField;

    @Override
    public void initialize(EndDateAfterStart constraintAnnotation) {
        this.startDateField = constraintAnnotation.startDateField();
        this.endDateField = constraintAnnotation.endDateField();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        
        // STEP 1: Null handling
        if (value == null) {
            return true;
        }

        try {
            // STEP 2: Extract field values using reflection
            Field startField = value.getClass().getDeclaredField(this.startDateField);
            Field endField = value.getClass().getDeclaredField(this.endDateField);
            
            startField.setAccessible(true);
            endField.setAccessible(true);
            
            LocalDate startDate = (LocalDate) startField.get(value);
            LocalDate endDate = (LocalDate) endField.get(value);

            // STEP 3: Handle null dates
            if (startDate == null || endDate == null) {
                return true;  // Delegate to @NotNull/@FutureOrToday for individual fields
            }

            // STEP 4: Check constraint: endDate > startDate
            boolean isValid = endDate.isAfter(startDate);

            if (!isValid) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                        "Ngày kết thúc (" + endDate + ") phải sau ngày khởi hành (" + startDate + ")"
                ).addConstraintViolation();
            }

            return isValid;

        } catch (NoSuchFieldException | IllegalAccessException e) {
            // Field not found or not accessible - let other validators handle it
            return true;
        }
    }
}

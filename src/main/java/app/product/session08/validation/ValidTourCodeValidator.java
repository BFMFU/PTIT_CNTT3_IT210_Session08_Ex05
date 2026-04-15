package app.product.session08.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * Validator for @ValidTourCode annotation
 * 
 * Format requirement: VN_##### hoặc INT_#####
 * Pattern: ^(VN_|INT_)\d{5}$
 * 
 * Ví dụ:
 *   ✓ VN_12345, INT_67890
 *   ✗ VN_1234 (4 số), INT_123456 (6 số), wrong_12345
 */
public class ValidTourCodeValidator implements ConstraintValidator<ValidTourCode, String> {

    private static final String TOUR_CODE_PATTERN = "^(VN_|INT_)\\d{5}$";
    private static final Pattern pattern = Pattern.compile(TOUR_CODE_PATTERN);

    @Override
    public void initialize(ValidTourCode constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        
        // STEP 1: Null handling (delegate to @NotBlank)
        if (value == null) {
            return true;
        }

        // STEP 2: Check pattern match
        // VietTravel tour codes must follow: VN_##### or INT_#####
        boolean isValid = pattern.matcher(value).matches();

        if (!isValid) {
            // Custom error message with more details
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Mã Tour không hợp lệ. Format đúng: VN_##### hoặc INT_##### (ví dụ: VN_12345)"
            ).addConstraintViolation();
        }

        return isValid;
    }
}

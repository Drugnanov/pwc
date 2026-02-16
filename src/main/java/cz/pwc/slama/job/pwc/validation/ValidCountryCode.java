package cz.pwc.slama.job.pwc.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validation annotation for country code in cca3 format.
 * Validates that the string is exactly 3 alphabetic characters (case-insensitive).
 *
 * Example valid values: "CZE", "USA", "ita", "DeU"
 * Example invalid values: "CZ", "CZEE", "C2E", "CZ-"
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
@Documented
@jakarta.validation.constraints.Pattern(regexp = ValidationConstants.CCA3_PATTERN, message = ValidationConstants.CCA3_INVALID_MESSAGE)
public @interface ValidCountryCode {

    String message() default ValidationConstants.CCA3_INVALID_MESSAGE;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}


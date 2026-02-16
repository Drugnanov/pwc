package cz.pwc.slama.job.pwc.validation;

/**
 * Validation constants for API parameters.
 */
public final class ValidationConstants {

    private ValidationConstants() {
        // Utility class - prevent instantiation
    }

    /**
     * Regular expression for cca3 country code format.
     * Requires exactly 3 alphabetic characters (case-insensitive).
     */
    public static final String CCA3_PATTERN = "^[a-zA-Z]{3}$";

    /**
     * Error message for invalid country code format.
     */
    public static final String CCA3_INVALID_MESSAGE = "Country code must be exactly 3 alphabetic characters";
}


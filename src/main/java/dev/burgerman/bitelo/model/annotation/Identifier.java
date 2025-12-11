package dev.burgerman.bitelo.model.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

import dev.burgerman.bitelo.util.PhoneNumberFormatUtil;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

@Documented
@Constraint(validatedBy = IdentifierValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface Identifier {
    String message() default "Invalid identifier. Must be a valid username or phone number.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    boolean allowNull() default false;

    // Username constraints
    int usernameMin() default 3;

    int usernameMax() default 30;
}

class IdentifierValidator implements ConstraintValidator<Identifier, String> {
    private boolean allowNull;
    private int usernameMin;
    private int usernameMax;

    @Override
    public void initialize(Identifier constraintAnnotation) {
        this.allowNull = constraintAnnotation.allowNull();
        this.usernameMin = constraintAnnotation.usernameMin();
        this.usernameMax = constraintAnnotation.usernameMax();
    }

    @Override
    public boolean isValid(String identifier, ConstraintValidatorContext context) {
        if (identifier == null) {
            if (allowNull)
                return true;
            addCustomMessage(context, "Identifier cannot be null");
            return false;
        }

        if (identifier.isEmpty()) {
            addCustomMessage(context, "Identifier cannot be empty");
            return false;
        }

        // Check if it's a valid phone number (E.164 format starts with +)
        if (identifier.startsWith("+")) {
            if (PhoneNumberFormatUtil.isValidE164Number(identifier)) {
                return true;
            }
            addCustomMessage(context, "Invalid phone number format");
            return false;
        }

        // Otherwise, validate as username
        if (identifier.length() < usernameMin || identifier.length() > usernameMax) {
            addCustomMessage(context, 
                String.format("Username must be between %d and %d characters", usernameMin, usernameMax));
            return false;
        }

        if (!identifier.matches("^[A-Za-z][A-Za-z0-9._-]*$")) {
            addCustomMessage(context,
                "Username must start with a letter and contain only letters, digits, '.', '_' or '-'");
            return false;
        }

        return true;
    }

    private void addCustomMessage(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
    }
}
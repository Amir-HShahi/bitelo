package dev.burgerman.bitelo.model.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

@Documented
@Constraint(validatedBy = UsernameValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface Username {
    String message() default "Invalid username.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    int min() default 3;

    int max() default 30;

    boolean allowNull() default false;

    boolean allowEmpty() default false;
}

class UsernameValidator implements ConstraintValidator<Username, String> {
    private int min;
    private int max;
    private boolean allowNull;
    private boolean allowEmpty;

    @Override
    public void initialize(Username constraintAnnotation) {
        this.min = constraintAnnotation.min();
        this.max = constraintAnnotation.max();
        this.allowNull = constraintAnnotation.allowNull();
        this.allowEmpty = constraintAnnotation.allowEmpty();
    }

    @Override
    public boolean isValid(String username, ConstraintValidatorContext context) {
        if (username == null) {
            if (allowNull)
                return true;
            addCustomMessage(context, "Username cannot be null");
            return false;
        }

        if (username.isEmpty()) {
            if (allowEmpty)
                return true;
            addCustomMessage(context, "Username cannot be empty");
            return false;
        }

        if (username.length() < min || username.length() > max) {
            addCustomMessage(context, String.format("Username must be between %d and %d characters", min, max));
            return false;
        }

        // Must start with a letter and contain only letters, digits, dot, underscore or
        // hyphen
        if (!username.matches("^[A-Za-z][A-Za-z0-9._-]*$")) {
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

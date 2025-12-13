package dev.burgerman.bitelo.model.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

import dev.burgerman.bitelo.util.PhoneNumberFormatUtil;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

@Documented
@Constraint(validatedBy = PhoneNumberValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface PhoneNumber {
    String message() default "Invalid phone number.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    boolean allowNull() default false;
}

class PhoneNumberValidator implements ConstraintValidator<PhoneNumber, String> {
    private boolean allowNull;

    @Override
    public void initialize(PhoneNumber constraintAnnotation) {
        this.allowNull = constraintAnnotation.allowNull();
    }

    @Override
    public boolean isValid(String phoneNumber, ConstraintValidatorContext context) {
        if (phoneNumber == null && !allowNull) {
            return false;
        }

        if (phoneNumber != null && phoneNumber.isEmpty()) {
            addCustomMessage(context, "Phone number cannot be empty");
            return false;
        }

        if (phoneNumber != null && !PhoneNumberFormatUtil.isValidE164Number(phoneNumber)) {
            addCustomMessage(context, "Invalid phone number.");
            return false;
        }

        return true;
    }

    private void addCustomMessage(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
    }
}
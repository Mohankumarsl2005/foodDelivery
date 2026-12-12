package com.fooddelivery.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates optional phone numbers: optional leading plus, digits,
 * spaces and dashes, 6 to 20 characters overall.
 */
@Documented
@Constraint(validatedBy = ValidPhoneValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPhone {

    String message() default
            "Phone number must be 6-20 characters and contain only digits, spaces, dashes or a leading +";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

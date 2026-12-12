package com.fooddelivery.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class ValidPhoneValidator implements ConstraintValidator<ValidPhone, String> {

    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9][0-9\\-\\s]{5,19}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // phone numbers are optional
        }
        return PHONE.matcher(value.trim()).matches();
    }
}

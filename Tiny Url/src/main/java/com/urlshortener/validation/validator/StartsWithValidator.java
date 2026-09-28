package com.urlshortener.validation.validator;
import jakarta.validation.ConstraintValidatorContext;

import com.urlshortener.validation.annotations.StartsWith;

import jakarta.validation.ConstraintValidator;

public class StartsWithValidator implements ConstraintValidator<StartsWith,String> {

    private String prefix;

    @Override
    public void initialize(StartsWith constraintAnnotaion) {
        this.prefix = constraintAnnotaion.value();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        return value.startsWith(prefix);
    }
    
}

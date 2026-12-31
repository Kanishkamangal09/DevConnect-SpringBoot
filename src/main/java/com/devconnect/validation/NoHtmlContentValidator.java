package com.devconnect.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * The logic behind {@link NoHtmlContent} (DC-64).
 *
 * Spring calls isValid() for every field annotated with @NoHtmlContent
 * when the request object is validated (because of @Valid in the controller).
 */
public class NoHtmlContentValidator implements ConstraintValidator<NoHtmlContent, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;   // "not provided" is fine — @NotBlank handles required-ness
        }
        return value.indexOf('<') < 0 && value.indexOf('>') < 0;
    }
}

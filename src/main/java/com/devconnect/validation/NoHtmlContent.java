package com.devconnect.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom Bean Validation constraint (DC-64): the annotated text must not contain
 * raw HTML. Any '<' or '>' character is rejected.
 *
 * Why: bios and project descriptions are shown in the frontend. If someone saves
 * "<script>...</script>", a careless frontend could run it in other users'
 * browsers (an XSS attack). Rejecting the characters at the API boundary
 * stops that early.
 *
 * null values are considered valid — combine with @NotBlank if the field is required.
 *
 * Usage:
 *   @NoHtmlContent
 *   private String bio;
 */
@Documented
@Constraint(validatedBy = NoHtmlContentValidator.class)   // the class that does the checking
@Target({ElementType.FIELD, ElementType.PARAMETER})       // can be placed on fields and parameters
@Retention(RetentionPolicy.RUNTIME)                       // must be visible at runtime for Spring to see it
public @interface NoHtmlContent {

    /** Error message returned when validation fails. */
    String message() default "Must not contain HTML (the characters < and > are not allowed)";

    /** Required by the Bean Validation spec (used for validation groups). */
    Class<?>[] groups() default {};

    /** Required by the Bean Validation spec (used to attach metadata). */
    Class<? extends Payload>[] payload() default {};
}

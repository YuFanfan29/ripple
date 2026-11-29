package io.github.yufanfan29.ripple.content.account;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.nio.charset.StandardCharsets;

/**
 * The string must take from {@code min} to {@code max} bytes in UTF-8. {@code @Size} cannot check
 * this, because it counts characters: "密" is one character but three bytes. A null value passes, so
 * that {@code @NotNull} reports it instead.
 */
@Target({FIELD, METHOD, PARAMETER})
@Retention(RUNTIME)
@Constraint(validatedBy = Utf8Length.Validator.class)
@interface Utf8Length {

  int min() default 0;

  int max() default Integer.MAX_VALUE;

  String message() default "must be {min} to {max} bytes in UTF-8";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  /** Checks {@link Utf8Length}. Bean Validation creates it, so it has to be public. */
  final class Validator implements ConstraintValidator<Utf8Length, String> {

    private int min;
    private int max;

    @Override
    public void initialize(Utf8Length constraint) {
      min = constraint.min();
      max = constraint.max();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
      if (value == null) {
        return true;
      }
      int bytes = value.getBytes(StandardCharsets.UTF_8).length;
      return bytes >= min && bytes <= max;
    }
  }
}

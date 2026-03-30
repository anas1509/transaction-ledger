package rs2.assignment.transaction_ledger.validator.signature;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import rs2.assignment.transaction_ledger.validator.implementation.IbanValidator;

import java.lang.annotation.*;

@Documented
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = IbanValidator.class)
public @interface ValidIban {

    String message() default "Invalid IBAN";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

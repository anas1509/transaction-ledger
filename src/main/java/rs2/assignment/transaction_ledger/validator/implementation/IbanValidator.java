package rs2.assignment.transaction_ledger.validator.implementation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.validator.routines.IBANValidator;
import rs2.assignment.transaction_ledger.validator.signature.ValidIban;

import java.util.Locale;

public class IbanValidator implements ConstraintValidator<ValidIban, String> {

    private final IBANValidator validator = IBANValidator.getInstance();

    @Override
    public boolean isValid(String iban, ConstraintValidatorContext context) {
        if (iban == null || iban.isBlank()) return false;

        String normalized = iban.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        return validator.isValid(normalized);
    }
}


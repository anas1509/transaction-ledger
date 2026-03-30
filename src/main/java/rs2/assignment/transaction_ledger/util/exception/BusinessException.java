package rs2.assignment.transaction_ledger.util.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BusinessException extends RuntimeException {

    /*
     * This class is a custom exception that is used for our custom exceptions
     */
    private static final long serialVersionUID = 1L;

    private String code;
    private String message;
    private int httpStatusCode;
    // we can add other fields depends on the need

    public BusinessException(String stackTrace) {
        super(stackTrace);
    }

    public BusinessException(String code, String message, int httpStatusCode) {
        super(message);
        this.code = code;
        this.message = message;
        this.httpStatusCode = httpStatusCode;
    }


}

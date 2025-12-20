package ee.taltech.iti0302.exception;

public class EmployeeAlreadyHasRequest extends RuntimeException {
    public EmployeeAlreadyHasRequest(String message) {
        super(message);
    }
}

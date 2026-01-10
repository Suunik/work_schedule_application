package ee.taltech.iti0302.exception;

public class EmployeeAlreadyInThisOrganization extends RuntimeException {
    public EmployeeAlreadyInThisOrganization(String message) {
        super(message);
    }
}

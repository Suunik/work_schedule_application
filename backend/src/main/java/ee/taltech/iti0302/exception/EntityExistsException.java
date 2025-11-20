package ee.taltech.iti0302.exception;

public class EntityExistsException extends RuntimeException{
    public EntityExistsException() {
        super("Username is already in use");
    }

    public EntityExistsException(String message) {
        super(message);
    }
}

package ee.taltech.iti0302.exception;

public class WrongLoginCredentialsException extends RuntimeException{
    public WrongLoginCredentialsException() {
        super("Wrong username or password");
    }
}

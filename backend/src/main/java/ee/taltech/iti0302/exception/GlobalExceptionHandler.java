package ee.taltech.iti0302.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleGeneric() {
        int status = HttpStatus.INTERNAL_SERVER_ERROR.value();
        String message = "Something went wrong";
        log.error(message);

        ErrorResponse error = new ErrorResponse(status, message);
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .findFirst()
                .orElse("Validation failed");

        ErrorResponse error = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                message
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(WrongLoginCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleWrongLoginCredentials(WrongLoginCredentialsException ex) {
        int status = HttpStatus.UNAUTHORIZED.value();
        String message = ex.getMessage();

        ErrorResponse error = new ErrorResponse(status, message);
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(EntityExistsException.class)
    public ResponseEntity<ErrorResponse> handleEntityExists(EntityExistsException ex) {
        int status = HttpStatus.CONFLICT.value();
        String message = ex.getMessage();

        ErrorResponse error = new ErrorResponse(status, message);
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(EmployeeAlreadyInThisOrganization.class)
    public ResponseEntity<ErrorResponse> handleEmployeeAlreadyInThisOrganization(EmployeeAlreadyInThisOrganization ex) {
        int status = HttpStatus.CONFLICT.value();
        String message = ex.getMessage();

        ErrorResponse error = new ErrorResponse(status, message);
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(EmployeeAlreadyHasRequest.class)
    public ResponseEntity<ErrorResponse> handleEmployeeAlreadyHasRequest(EmployeeAlreadyHasRequest ex) {
        int status = HttpStatus.CONFLICT.value();
        String message = ex.getMessage();

        ErrorResponse error = new ErrorResponse(status, message);
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex) {
        int status = HttpStatus.FORBIDDEN.value();
        String message = ex.getMessage();

        ErrorResponse error = new ErrorResponse(status, message);
        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(ShiftTimeException.class)
    public ResponseEntity<ErrorResponse> handleShiftTimeException(ShiftTimeException ex) {
        int status = HttpStatus.CONFLICT.value();
        String message = ex.getMessage();

        ErrorResponse error = new ErrorResponse(status, message);
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }
}

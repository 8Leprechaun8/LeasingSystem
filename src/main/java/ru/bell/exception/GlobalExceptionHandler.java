package ru.bell.exception;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler({
            CarNotFoundException.class,
            ClientNotFoundException.class,
            IncorrectPaymentSumException.class,
            LeasingContractFoundException.class
    })
    ResponseEntity<Object> handleConflictInternalServer(Exception ex, WebRequest request) {
        String bodyOfResponse = ex.getMessage();
        return super.handleExceptionInternal(ex, Map.of("message", bodyOfResponse),
                new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @ExceptionHandler({
            VinInputException.class,
            YearInputException.class,
            PassportInputException.class,
            PhoneInputException.class
    })
    ResponseEntity<Object> handleConflictValidation(Exception ex, WebRequest request) {
        String bodyOfResponse = ex.getMessage();
        return super.handleExceptionInternal(ex, Map.of("message", bodyOfResponse),
                new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler({
            UserFoundException.class
    })
    ResponseEntity<Object> handleConflictSignUp(Exception ex, WebRequest request) {
        String bodyOfResponse = ex.getMessage();
        return super.handleExceptionInternal(ex, Map.of("message", bodyOfResponse),
                new HttpHeaders(), HttpStatus.UNAUTHORIZED, request);
    }
}

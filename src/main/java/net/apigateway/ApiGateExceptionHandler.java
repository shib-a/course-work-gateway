package net.apigateway;

import net.apigateway.exceptions.TooManyRequestsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiGateExceptionHandler {
    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<Map<String,String>> handleRateLimit(TooManyRequestsException exception){
        Map<String, String> responseBody = new HashMap<>();
        responseBody.put("error", exception.getMessage());
        return ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .body(responseBody);
    }
}

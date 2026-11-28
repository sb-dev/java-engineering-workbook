package training.day08.spring.common;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(TransferService.KeyConflictException.class)
    ResponseEntity<Map<String,String>> conflict(TransferService.KeyConflictException exception) {
        return ResponseEntity.status(409).body(Map.of("error",exception.getMessage()));
    }
    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String,String>> invalid(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(Map.of("error",exception.getMessage()));
    }
}

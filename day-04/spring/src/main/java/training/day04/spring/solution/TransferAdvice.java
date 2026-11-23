package training.day04.spring.solution;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Optional exercise extension. */
@RestControllerAdvice
public final class TransferAdvice {
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> rejected(IllegalStateException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("transfer rejected");
    }
}

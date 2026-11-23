package training.day06.spring.solution;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import training.day06.spring.common.ErrorResponse;
import training.day06.spring.common.TransactionNotFoundException;

/** Reference handlers return stable, safe messages rather than raw exception details. */
@RestControllerAdvice(basePackageClasses = TransactionController.class)
@Profile("reference")
public final class TransactionErrorAdvice {
    @ExceptionHandler(TransactionNotFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(TransactionNotFoundException ignored) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("TRANSACTION_NOT_FOUND", "No transaction was found."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> invalidId(IllegalArgumentException ignored) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("INVALID_REQUEST", "Transaction ID is invalid."));
    }
}

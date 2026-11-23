package training.day06.spring.exercise;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Exercise: add @ExceptionHandler methods for the two cases in exercise.md. */
@RestControllerAdvice(basePackageClasses = TransactionController.class)
@Profile("!reference")
public final class TransactionErrorAdvice {
    // Implement your handlers here. This class is intentionally incomplete.
}

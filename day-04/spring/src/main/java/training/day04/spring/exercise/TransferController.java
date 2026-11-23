package training.day04.spring.exercise;

import org.springframework.http.ResponseEntity;

import training.day04.spring.shared.TransferService;

/** Add MVC annotations and the route described in exercise.md. */
public final class TransferController {
    private final TransferService service;

    public TransferController(TransferService service) {
        this.service = service;
    }

    public ResponseEntity<String> create(TransferRequest request) {
        throw new UnsupportedOperationException("Implement the validated POST endpoint in exercise.md");
    }
}

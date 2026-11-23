package training.day04.spring.solution;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import training.day04.spring.shared.TransferService;

/** Not scanned by Day04Application; its reference test imports it explicitly. */
@RestController
public final class TransferController {
    private final TransferService service;

    public TransferController(TransferService service) {
        this.service = service;
    }

    @PostMapping("/transfers")
    public ResponseEntity<String> create(@Valid @RequestBody TransferRequest request) {
        String id = service.create(request.accountId(), request.amountPence());
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }
}

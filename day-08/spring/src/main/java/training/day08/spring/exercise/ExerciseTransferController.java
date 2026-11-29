package training.day08.spring.exercise;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import training.day08.spring.common.CreateTransferRequest;
import training.day08.spring.common.TransferService;

@RestController
@RequestMapping("/transfers")
public class ExerciseTransferController {
    private final TransferService service;
    public ExerciseTransferController(TransferService service) { this.service=service; }

    @PostMapping
    public ResponseEntity<TransferService.Transfer> submit(
            @RequestHeader("Idempotency-Key") String key, @Valid @RequestBody CreateTransferRequest request) {
        throw new UnsupportedOperationException("TODO HTTP mapping; see day-08/spring/idempotent-transfer-http-mapping.md");
    }
}

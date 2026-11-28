package training.day08.spring.solution;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import training.day08.spring.common.CreateTransferRequest;
import training.day08.spring.common.TransferService;

@RestController
@RequestMapping("/transfers")
public class ReferenceTransferController {
    private final TransferService service;
    public ReferenceTransferController(TransferService service) { this.service=service; }

    @PostMapping
    public ResponseEntity<TransferService.Transfer> submit(
            @RequestHeader("Idempotency-Key") String key, @Valid @RequestBody CreateTransferRequest request) {
        var result=service.submit(key,new TransferService.Command(
                request.fromAccount(),request.toAccount(),request.amountMinor()));
        return ResponseEntity.status(result.replay()?200:201).body(result.transfer());
    }
}

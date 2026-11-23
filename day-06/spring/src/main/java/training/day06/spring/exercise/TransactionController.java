package training.day06.spring.exercise;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import training.day06.spring.common.TransactionRecord;
import training.day06.spring.common.TransactionService;

/** Provided controller. Add exception mapping in TransactionErrorAdvice, not here. */
@RestController
@Profile("!reference")
public final class TransactionController {
    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @GetMapping("/transactions/{id}")
    public TransactionRecord get(@PathVariable String id) {
        return service.findById(id);
    }
}

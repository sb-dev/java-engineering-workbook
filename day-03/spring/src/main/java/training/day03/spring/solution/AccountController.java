package training.day03.spring.solution;

import training.day03.spring.shared.AccountLookup;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Reference controller imported only by its MVC reference check. */
@RestController
public final class AccountController {
    private final AccountLookup lookup;

    public AccountController(AccountLookup lookup) {
        this.lookup = lookup;
    }

    @GetMapping("/accounts/{accountId}")
    public String findAccountLabel(@PathVariable String accountId) {
        return lookup.findLabel(accountId);
    }
}

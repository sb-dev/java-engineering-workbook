package training.day03.spring.exercise;

import training.day03.spring.shared.AccountLookup;

/** Add the MVC annotations and GET mapping specified in exercise.md. */
public final class AccountController {
    private final AccountLookup lookup;

    public AccountController(AccountLookup lookup) {
        this.lookup = lookup;
    }

    public String findAccountLabel(String accountId) {
        throw new UnsupportedOperationException("Implement GET /accounts/{accountId} in exercise.md");
    }
}

package training.day03.spring.shared;

import org.springframework.stereotype.Service;

/** In-memory fixture so normal Spring wiring has a concrete lookup bean. */
@Service
public final class DemoAccountLookup implements AccountLookup {
    @Override
    public String findLabel(String accountId) {
        return "demo-" + accountId;
    }
}

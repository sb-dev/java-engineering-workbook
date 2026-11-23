package training.day04.spring.shared;

import org.springframework.stereotype.Service;

/** A local fixture. It does not store transfers or contact another service. */
@Service
public final class DemoTransferService implements TransferService {
    @Override
    public String create(String accountId, long amountPence) {
        return "demo-" + accountId;
    }
}

package training.day08.exercise.transfers;

import java.util.List;
import java.util.Map;

public final class TransferProcessor {
    public record TransferRequest(String idempotencyKey, String fromAccount, String toAccount, long amountMinor) {}
    public enum Status { POSTED, DECLINED }
    public record TransferResult(String idempotencyKey, Status status, long fromBalance, long toBalance) {}
    public record LedgerEntry(String idempotencyKey, String account, long deltaMinor) {}

    public TransferProcessor(Map<String, Long> initialBalances) {
        // TODO: validate and retain an independent copy.
    }
    public TransferResult submit(TransferRequest request) { throw new UnsupportedOperationException("TODO"); }
    public Map<String, Long> balances() { throw new UnsupportedOperationException("TODO"); }
    public List<LedgerEntry> ledger() { throw new UnsupportedOperationException("TODO"); }
}

package training.day08.solution.transfers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Single-process model. The lock is not a durable database transaction. */
public final class TransferProcessor {
    public record TransferRequest(String idempotencyKey, String fromAccount, String toAccount, long amountMinor) {}
    public enum Status { POSTED, DECLINED }
    public record TransferResult(String idempotencyKey, Status status, long fromBalance, long toBalance) {}
    public record LedgerEntry(String idempotencyKey, String account, long deltaMinor) {}
    private record Completed(TransferRequest request, TransferResult result) {}
    private final Map<String, Long> balances = new HashMap<>();
    private final Map<String, Completed> completed = new HashMap<>();
    private final List<LedgerEntry> entries = new ArrayList<>();

    public TransferProcessor(Map<String, Long> initialBalances) {
        if (initialBalances == null) throw new IllegalArgumentException("balances are required");
        initialBalances.forEach((account, amount) -> {
            text(account);
            if (amount == null || amount < 0) throw new IllegalArgumentException("balance must be non-negative");
            balances.put(account, amount);
        });
    }

    public synchronized TransferResult submit(TransferRequest request) {
        if (request == null) throw new IllegalArgumentException("request is required");
        text(request.idempotencyKey()); text(request.fromAccount()); text(request.toAccount());
        if (request.amountMinor() <= 0 || request.fromAccount().equals(request.toAccount())
                || !balances.containsKey(request.fromAccount()) || !balances.containsKey(request.toAccount())) {
            throw new IllegalArgumentException("invalid transfer");
        }
        Completed previous = completed.get(request.idempotencyKey());
        if (previous != null) {
            if (!previous.request().equals(request)) throw new IllegalArgumentException("key has different parameters");
            return previous.result();
        }
        long from = balances.get(request.fromAccount());
        long to = balances.get(request.toAccount());
        Status status = Status.DECLINED;
        if (from >= request.amountMinor()) {
            // Do every fallible arithmetic operation before changing state.
            long nextFrom = Math.subtractExact(from, request.amountMinor());
            long nextTo = Math.addExact(to, request.amountMinor());
            balances.put(request.fromAccount(), nextFrom);
            balances.put(request.toAccount(), nextTo);
            entries.add(new LedgerEntry(request.idempotencyKey(), request.fromAccount(), -request.amountMinor()));
            entries.add(new LedgerEntry(request.idempotencyKey(), request.toAccount(), request.amountMinor()));
            from = nextFrom; to = nextTo; status = Status.POSTED;
        }
        TransferResult result = new TransferResult(request.idempotencyKey(), status, from, to);
        completed.put(request.idempotencyKey(), new Completed(request, result));
        return result;
    }

    public synchronized Map<String, Long> balances() { return Map.copyOf(balances); }
    public synchronized List<LedgerEntry> ledger() { return List.copyOf(entries); }
    private static void text(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("non-blank text required");
    }
}

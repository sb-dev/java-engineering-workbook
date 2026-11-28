package training.day08.solution.reconciliation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Reconciler {
    public record BankRecord(String bankId, String transferId, long amountMinor) {}
    public record Correction(String bankId, String transferId, long deltaMinor) {}
    public record Snapshot(Map<String, Long> expected, List<BankRecord> rows, int nextIndex,
                           List<Correction> corrections, List<BankRecord> unmatched) {
        public Snapshot {
            if (expected == null || rows == null || corrections == null || unmatched == null)
                throw new IllegalArgumentException("snapshot fields required");
            if (expected.entrySet().stream().anyMatch(e -> e.getKey() == null || e.getValue() == null)
                    || rows.stream().anyMatch(java.util.Objects::isNull)
                    || corrections.stream().anyMatch(java.util.Objects::isNull)
                    || unmatched.stream().anyMatch(java.util.Objects::isNull))
                throw new IllegalArgumentException("snapshot cannot contain null members");
            expected = Map.copyOf(expected); rows = List.copyOf(rows);
            corrections = List.copyOf(corrections); unmatched = List.copyOf(unmatched);
        }
    }
    private final Map<String, Long> expected;
    private final List<BankRecord> rows;
    private final Set<String> seen = new HashSet<>();
    private final Set<String> matched = new HashSet<>();
    private final List<Correction> corrections = new ArrayList<>();
    private final List<BankRecord> unmatched = new ArrayList<>();
    private int nextIndex;

    public Reconciler(Map<String, Long> expected, List<BankRecord> rows) {
        if (expected == null || rows == null) throw new IllegalArgumentException("inputs required");
        expected.forEach((id, amount) -> {
            text(id);
            if (amount == null || amount < 0) throw new IllegalArgumentException("invalid expected amount");
        });
        Map<String, BankRecord> byId = new HashMap<>();
        Map<String, String> byTransfer = new HashMap<>();
        for (BankRecord row : rows) {
            if (row == null) throw new IllegalArgumentException("row required");
            text(row.bankId()); text(row.transferId());
            if (row.amountMinor() < 0) throw new IllegalArgumentException("invalid bank amount");
            BankRecord previous = byId.putIfAbsent(row.bankId(), row);
            if (previous != null && !previous.equals(row)) throw new IllegalArgumentException("bank ID conflict");
            String previousBank = byTransfer.putIfAbsent(row.transferId(), row.bankId());
            if (previousBank != null && !previousBank.equals(row.bankId()))
                throw new IllegalArgumentException("ambiguous transfer match");
        }
        this.expected = Map.copyOf(expected); this.rows = List.copyOf(rows);
    }

    public synchronized int processNext(int maxRecords) {
        if (maxRecords <= 0) throw new IllegalArgumentException("positive batch size required");
        int stop = (int) Math.min(rows.size(), (long) nextIndex + maxRecords);
        while (nextIndex < stop) {
            BankRecord row = rows.get(nextIndex);
            if (seen.add(row.bankId())) {
                Long amount = expected.get(row.transferId());
                if (amount == null) unmatched.add(row);
                else {
                    matched.add(row.transferId());
                    long difference = Math.subtractExact(row.amountMinor(), amount);
                    if (difference != 0) corrections.add(new Correction(row.bankId(), row.transferId(), difference));
                }
            }
            nextIndex++;
        }
        return nextIndex;
    }

    public synchronized Snapshot checkpoint() {
        return new Snapshot(expected, rows, nextIndex, corrections, unmatched);
    }
    public static Reconciler restore(Snapshot snapshot) {
        if (snapshot == null) throw new IllegalArgumentException("snapshot required");
        Reconciler restored = new Reconciler(snapshot.expected(), snapshot.rows());
        if (snapshot.nextIndex() < 0 || snapshot.nextIndex() > snapshot.rows().size())
            throw new IllegalArgumentException("invalid checkpoint position");
        if (snapshot.nextIndex() > 0) restored.processNext(snapshot.nextIndex());
        if (!restored.checkpoint().equals(snapshot)) throw new IllegalArgumentException("checkpoint effects do not match its prefix");
        return restored;
    }
    public synchronized Set<String> missingTransfers() {
        Set<String> missing = new HashSet<>(expected.keySet());
        missing.removeAll(matched);
        return Set.copyOf(missing);
    }
    private static void text(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("non-blank ID required");
    }
}

package training.day08.exercise.reconciliation;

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
    public Reconciler(Map<String, Long> expected, List<BankRecord> rows) { /* TODO */ }
    public int processNext(int maxRecords) { throw new UnsupportedOperationException("TODO"); }
    public Snapshot checkpoint() { throw new UnsupportedOperationException("TODO"); }
    public static Reconciler restore(Snapshot snapshot) { throw new UnsupportedOperationException("TODO"); }
    public Set<String> missingTransfers() { throw new UnsupportedOperationException("TODO"); }
}

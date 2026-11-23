package training.day03.solution;

import training.day03.common.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class TransactionGrouper {
    private TransactionGrouper() {
    }

    public static Map<String, List<Transaction>> groupByAccount(List<Transaction> transactions) {
        if (transactions == null) {
            throw new IllegalArgumentException("transactions must not be null");
        }

        Map<String, Transaction> byId = new HashMap<>();
        Map<String, List<Transaction>> groups = new HashMap<>();
        for (Transaction current : transactions) {
            validate(current);
            Transaction first = byId.putIfAbsent(current.transactionId(), current);
            if (first == null) {
                groups.computeIfAbsent(current.accountId(), key -> new ArrayList<>()).add(current);
            } else if (!first.equals(current)) {
                throw new IllegalArgumentException("conflicting transaction ID: " + current.transactionId());
            }
        }
        return groups;
    }

    public static Map<String, Long> totalsByAccount(List<Transaction> transactions) {
        Map<String, List<Transaction>> groups = groupByAccount(transactions);
        Map<String, Long> totals = new HashMap<>();
        for (Map.Entry<String, List<Transaction>> entry : groups.entrySet()) {
            long total = 0L;
            for (Transaction transaction : entry.getValue()) {
                total = Math.addExact(total, transaction.amountPence());
            }
            totals.put(entry.getKey(), total);
        }
        return totals;
    }

    private static void validate(Transaction transaction) {
        if (transaction == null || transaction.transactionId() == null
                || transaction.transactionId().isBlank() || transaction.accountId() == null
                || transaction.accountId().isBlank()) {
            throw new IllegalArgumentException("transaction and IDs must be nonblank");
        }
    }
}

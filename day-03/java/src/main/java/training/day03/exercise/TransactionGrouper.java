package training.day03.exercise;

import java.util.List;
import java.util.Map;

import training.day03.common.Transaction;

/** Complete the grouping challenge and optional totals extension in exercise.md. */
public final class TransactionGrouper {
    private TransactionGrouper() {
    }

    public static Map<String, List<Transaction>> groupByAccount(List<Transaction> transactions) {
        throw new UnsupportedOperationException("Implement groupByAccount in exercise.md");
    }

    public static Map<String, Long> totalsByAccount(List<Transaction> transactions) {
        throw new UnsupportedOperationException("Optional: implement totalsByAccount in exercise.md");
    }
}

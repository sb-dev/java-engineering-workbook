package training.day03.solution;

import training.day03.common.Transaction;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionGrouperCoreReferenceCheck {
    private static Transaction tx(String id, String account, long pence) {
        return new Transaction(id, account, pence);
    }

    @Test
    void groupsByAccountAndPreservesEncounterOrder() {
        Transaction a1 = tx("t1", "A", 500);
        Transaction b1 = tx("t2", "B", -100);
        Transaction a2 = tx("t3", "A", 200);
        Map<String, List<Transaction>> groups = TransactionGrouper.groupByAccount(List.of(a1, b1, a2));
        assertThat(groups).containsOnlyKeys("A", "B");
        assertThat(groups.get("A")).containsExactly(a1, a2);
        assertThat(groups.get("B")).containsExactly(b1);
    }

    @Test
    void skipsExactDuplicatesAndKeepsFirstRecord() {
        Transaction first = tx("t1", "A", 500);
        Transaction equal = tx("t1", "A", 500);
        Map<String, List<Transaction>> groups = TransactionGrouper.groupByAccount(List.of(first, equal));
        assertThat(groups.get("A")).hasSize(1);
        assertThat(groups.get("A").getFirst()).isSameAs(first);
    }

    @Test
    void rejectsConflictingAccountOrAmount() {
        assertThatThrownBy(() -> TransactionGrouper.groupByAccount(List.of(
                tx("t1", "A", 10), tx("t1", "B", 10)))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> TransactionGrouper.groupByAccount(List.of(
                tx("t1", "A", 10), tx("t1", "A", 11)))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void emptyInputAndZeroOrNegativeAmountsAreValid() {
        assertThat(TransactionGrouper.groupByAccount(List.of())).isEmpty();
        assertThat(TransactionGrouper.groupByAccount(List.of(tx("zero", "A", 0), tx("refund", "A", -4)))
                .get("A")).extracting(Transaction::amountPence).containsExactly(0L, -4L);
    }

    @Test
    void rejectsNullListOrRecord() {
        assertThatThrownBy(() -> TransactionGrouper.groupByAccount(null))
                .isInstanceOf(IllegalArgumentException.class);
        List<Transaction> withNull = new ArrayList<>();
        withNull.add(null);
        assertThatThrownBy(() -> TransactionGrouper.groupByAccount(withNull))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsBlankOrNullIds() {
        for (Transaction invalid : List.of(
                tx(null, "A", 1), tx("", "A", 1), tx("  ", "A", 1),
                tx("t", null, 1), tx("t", "", 1), tx("t", "\t ", 1))) {
            assertThatThrownBy(() -> TransactionGrouper.groupByAccount(List.of(invalid)))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    void leavesInputListUnmodified() {
        List<Transaction> input = new ArrayList<>(List.of(tx("x", "A", 1), tx("x", "A", 1)));
        List<Transaction> before = List.copyOf(input);
        TransactionGrouper.groupByAccount(input);
        assertThat(input).containsExactlyElementsOf(before);
    }
}

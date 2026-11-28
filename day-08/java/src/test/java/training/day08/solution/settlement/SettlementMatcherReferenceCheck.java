package training.day08.solution.settlement;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static training.day08.solution.settlement.SettlementMatcher.*;

class SettlementMatcherReferenceCheck {
    private final SettlementMatcher matcher = new SettlementMatcher();
    private final List<Transfer> transfers = List.of(new Transfer("a", "bank", "GBP", 100),
            new Transfer("b", "bank", "GBP", 200));

    @Test void exposesShortfallOrSurplusWithoutChangingHistory() {
        var ids = new ArrayList<>(List.of("a", "b"));
        var result = matcher.match(transfers, new SettlementLine("s", "bank", "GBP", ids, 280));
        ids.clear();
        assertEquals(new Result(300, 280, 20, 0, List.of("a", "b")), result);
        assertThrows(UnsupportedOperationException.class, () -> result.transferIds().clear());
        assertEquals(25, matcher.match(transfers, new SettlementLine("s", "bank", "GBP", List.of("a"), 125)).surplusMinor());
    }
    @Test void doesNotMixCurrenciesOrDoubleCountMembers() {
        assertThrows(IllegalArgumentException.class, () -> matcher.match(List.of(transfers.getFirst(), transfers.getFirst()),
                new SettlementLine("s", "bank", "GBP", List.of("a"), 100)));
        assertThrows(IllegalArgumentException.class, () -> matcher.match(transfers,
                new SettlementLine("s", "bank", "EUR", List.of("a"), 100)));
        assertThrows(IllegalArgumentException.class, () -> matcher.match(transfers,
                new SettlementLine("s", "other", "GBP", List.of("a"), 100)));
        assertThrows(IllegalArgumentException.class, () -> matcher.match(transfers,
                new SettlementLine("s", "bank", "GBP", List.of("a", "a"), 100)));
        assertThrows(IllegalArgumentException.class, () -> matcher.match(transfers,
                new SettlementLine("s", "bank", "GBP", List.of("unknown"), 100)));
        assertThrows(IllegalArgumentException.class, () -> matcher.match(transfers,
                new SettlementLine("s", "bank", "GBP", List.of(), 0)));
    }
    @Test void arithmeticOverflowCannotBecomeAFalseMatch() {
        var huge = List.of(new Transfer("a", "bank", "GBP", Long.MAX_VALUE), new Transfer("b", "bank", "GBP", 1));
        assertThrows(ArithmeticException.class, () -> matcher.match(huge,
                new SettlementLine("s", "bank", "GBP", List.of("a", "b"), 0)));
    }
}

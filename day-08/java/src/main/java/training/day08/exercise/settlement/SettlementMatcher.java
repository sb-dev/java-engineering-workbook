package training.day08.exercise.settlement;

import java.util.List;

public final class SettlementMatcher {
    public record Transfer(String id, String account, String currency, long amountMinor) {}
    public record SettlementLine(String id, String account, String currency, List<String> transferIds, long receivedMinor) {}
    public record Result(long expectedMinor, long receivedMinor, long shortfallMinor, long surplusMinor, List<String> transferIds) {
        public Result { transferIds = List.copyOf(transferIds); }
    }
    public Result match(List<Transfer> transfers, SettlementLine line) { throw new UnsupportedOperationException("TODO"); }
}

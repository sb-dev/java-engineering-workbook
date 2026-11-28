package training.day08.solution.settlement;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SettlementMatcher {
    public record Transfer(String id, String account, String currency, long amountMinor) {}
    public record SettlementLine(String id, String account, String currency, List<String> transferIds, long receivedMinor) {}
    public record Result(long expectedMinor, long receivedMinor, long shortfallMinor, long surplusMinor, List<String> transferIds) {
        public Result { transferIds = List.copyOf(transferIds); }
    }

    public Result match(List<Transfer> transfers, SettlementLine line) {
        if (transfers == null || line == null || line.transferIds() == null)
            throw new IllegalArgumentException("inputs required");
        text(line.id()); text(line.account()); text(line.currency());
        if (line.receivedMinor() < 0 || line.transferIds().isEmpty()) throw new IllegalArgumentException("invalid settlement");
        Map<String, Transfer> index = new HashMap<>();
        for (Transfer transfer : transfers) {
            if (transfer == null) throw new IllegalArgumentException("transfer required");
            text(transfer.id()); text(transfer.account()); text(transfer.currency());
            if (transfer.amountMinor() <= 0 || index.putIfAbsent(transfer.id(), transfer) != null)
                throw new IllegalArgumentException("invalid or duplicate transfer");
        }
        long expected = 0;
        Set<String> used = new HashSet<>();
        for (String id : line.transferIds()) {
            text(id);
            Transfer transfer = index.get(id);
            if (!used.add(id) || transfer == null || !transfer.account().equals(line.account())
                    || !transfer.currency().equals(line.currency())) throw new IllegalArgumentException("invalid settlement member");
            expected = Math.addExact(expected, transfer.amountMinor());
        }
        long difference = Math.subtractExact(expected, line.receivedMinor());
        return new Result(expected, line.receivedMinor(), Math.max(0, difference), Math.max(0, -difference), line.transferIds());
    }
    private static void text(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("non-blank text required");
    }
}

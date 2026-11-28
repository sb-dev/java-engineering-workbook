package training.day08.solution.partner;

public final class PartnerTransfer {
    public enum Status { CREATED, SENT, UNKNOWN, SUCCEEDED, FAILED }
    public enum PartnerResult { PENDING, SUCCEEDED, FAILED }
    public enum NextAction { SEND_WITH_SAME_KEY, QUERY_STATUS, NONE }
    private final String requestKey;
    private Status status = Status.CREATED;

    public PartnerTransfer(String requestKey) {
        if (requestKey == null || requestKey.isBlank()) throw new IllegalArgumentException("request key required");
        this.requestKey = requestKey;
    }
    public String requestKey() { return requestKey; }
    public synchronized Status status() { return status; }
    public synchronized Status submit() {
        if (status == Status.CREATED) status = Status.SENT;
        return status;
    }
    public synchronized Status timeout() {
        if (status == Status.CREATED) throw new IllegalStateException("not sent");
        if (status == Status.SENT) status = Status.UNKNOWN;
        return status;
    }
    public synchronized Status observe(PartnerResult result) {
        if (result == null) throw new IllegalArgumentException("result required");
        if (status == Status.CREATED) throw new IllegalStateException("not sent");
        if (result == PartnerResult.PENDING) return status;
        Status observed = result == PartnerResult.SUCCEEDED ? Status.SUCCEEDED : Status.FAILED;
        if ((status == Status.SUCCEEDED || status == Status.FAILED) && status != observed)
            throw new IllegalStateException("conflicting final result");
        status = observed;
        return status;
    }
    public synchronized NextAction nextAction() {
        return switch (status) {
            case CREATED -> NextAction.SEND_WITH_SAME_KEY;
            case SENT, UNKNOWN -> NextAction.QUERY_STATUS;
            case SUCCEEDED, FAILED -> NextAction.NONE;
        };
    }
}

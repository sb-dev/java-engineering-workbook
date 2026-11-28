package training.day08.exercise.partner;

public final class PartnerTransfer {
    public enum Status { CREATED, SENT, UNKNOWN, SUCCEEDED, FAILED }
    public enum PartnerResult { PENDING, SUCCEEDED, FAILED }
    public enum NextAction { SEND_WITH_SAME_KEY, QUERY_STATUS, NONE }
    public PartnerTransfer(String requestKey) { /* TODO */ }
    public String requestKey() { throw new UnsupportedOperationException("TODO"); }
    public Status status() { throw new UnsupportedOperationException("TODO"); }
    public Status submit() { throw new UnsupportedOperationException("TODO"); }
    public Status timeout() { throw new UnsupportedOperationException("TODO"); }
    public Status observe(PartnerResult result) { throw new UnsupportedOperationException("TODO"); }
    public NextAction nextAction() { throw new UnsupportedOperationException("TODO"); }
}

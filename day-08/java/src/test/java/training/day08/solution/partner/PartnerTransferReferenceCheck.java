package training.day08.solution.partner;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static training.day08.solution.partner.PartnerTransfer.*;

class PartnerTransferReferenceCheck {
    @Test void lostCallbackLeavesAnUnknownOutcomeUntilReconciled() {
        var transfer = new PartnerTransfer("provider-key");
        assertEquals(NextAction.SEND_WITH_SAME_KEY, transfer.nextAction());
        assertEquals(Status.SENT, transfer.submit());
        assertEquals(Status.UNKNOWN, transfer.timeout());
        assertEquals(NextAction.QUERY_STATUS, transfer.nextAction());
        assertEquals(Status.UNKNOWN, transfer.submit());
        assertEquals(Status.UNKNOWN, transfer.observe(PartnerResult.PENDING));
        assertEquals(Status.SUCCEEDED, transfer.observe(PartnerResult.SUCCEEDED));
        assertEquals(Status.SUCCEEDED, transfer.observe(PartnerResult.SUCCEEDED));
        assertEquals(Status.SUCCEEDED, transfer.timeout());
        assertEquals(NextAction.NONE, transfer.nextAction());
        assertEquals("provider-key", transfer.requestKey());
    }
    @Test void rejectsUnsentObservationsAndContradictoryFinalResults() {
        var transfer = new PartnerTransfer("key");
        assertThrows(IllegalStateException.class, transfer::timeout);
        assertThrows(IllegalStateException.class, () -> transfer.observe(PartnerResult.SUCCEEDED));
        assertThrows(IllegalArgumentException.class, () -> transfer.observe(null));
        transfer.submit();
        assertEquals(Status.FAILED, transfer.observe(PartnerResult.FAILED));
        assertThrows(IllegalStateException.class, () -> transfer.observe(PartnerResult.SUCCEEDED));
        assertEquals(Status.FAILED, transfer.status());
        assertThrows(IllegalArgumentException.class, () -> new PartnerTransfer(" "));
    }
}

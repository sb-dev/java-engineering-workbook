# B11 — Appointment booking

## Apply the reservation contract to slots

Use the same `ReservationBook` with one resource ID per clinician and fixed, non-overlapping slot. For instance, initialise the book with `clinician-7@2026-02-03T09:00Z` and `clinician-7@2026-02-03T09:30Z`. Use the authenticated patient's identity as the customer ID. All hold, token and confirmation rules from B02 still apply.

## Verify the appointment-specific behaviour

1. Patient A holds the 09:00 slot. A repeat hold by A before expiry returns the same token and deadline. A hold on 09:00 by B returns empty while A's hold is active.
2. B holds 09:30 independently. Try to confirm A's slot with B's identity or token. Expect an empty result, then confirm both slots with their matching inputs and assert distinct booking IDs.
3. Simulate a lost response after confirming A's slot. Advance past its former hold deadline and repeat the same slot ID, authenticated patient and token. Expect the original booking. In a different run, expire an unconfirmed hold and verify that a replacement gets a fresh token.

Reusing the state machine lets the tests focus on the mapping from appointment records to resource IDs. An extra map keyed only by patient would impose a new restriction on a patient's bookings.

## Handle variable durations

Two distinct IDs can represent overlapping intervals. For example, `[09:00,09:45)` overlaps `[09:30,10:00)` for the same clinician. Define a half-open interval so adjacent appointments can meet at an endpoint. Make the overlap check and booking write one atomic decision, for example by locking the clinician's schedule while checking the interval. Keep retry identity distinct from the interval rule so a repeated confirmation returns its saved result. Test concurrent overlapping bookings and adjacent bookings under the new design.

## Reference

[Exercise brief](../java/exercises/b02-b11-reservations-and-appointments.md#b11--appointment-booking-transfer) · [Reference implementation](../java/src/main/java/training/day08/solution/reservations/ReservationBook.java) · [Reference check](../java/src/test/java/training/day08/solution/reservations/ReservationBookReferenceCheck.java)

# Reservations

## B02 — Last-seat reservations

Start with [`ReservationBook`](../src/main/java/training/day08/exercise/reservations/ReservationBook.java). Write tests under `src/test/java/training/day08/exercise/reservations/`.

Goal: keep a seat exclusive while its temporary hold is valid.

Core: 30–40 minutes. Payments are outside this case.

### Task

Implement the constructor, `hold`, `confirm` and `bookings` for fixed seat IDs. In tests, advance a controlled clock to the exact expiry and use a deterministic token supplier. Explain cancellation and recovery after the core passes.

### API

```java
ReservationBook(Set<String> seats, Clock clock, Duration ttl, Supplier<String> tokens)
Optional<Hold> hold(String seatId, String authenticatedCustomerId)
Optional<Booking> confirm(String seatId, String authenticatedCustomerId, String token)
Map<String, Booking> bookings()

record Hold(String token, String seatId, String customerId, Instant expiresAt) {}
record Booking(String bookingId, String seatId, String customerId, String holdToken) {}
```

### Contract

Copy the known-seat set. The clock, token supplier and positive TTL are required. Null inputs, blank IDs or tokens, unknown seats and a zero/negative TTL cause `IllegalArgumentException`. The customer ID is supplied by a trusted authentication adapter; it is not a request-body claim.

A free or expired seat can acquire a hold. Sample the clock once after entering the atomic operation. A hold is valid only while `now < expiresAt`. The same customer's hold retry returns the original token and deadline. Another customer gets empty while that hold is active. A new hold uses a fresh, non-blank generated token. A faulty supplier that repeats a token causes `IllegalStateException`, with no state change.

Confirmation requires the correct seat, customer and current token before expiry. A failed match returns empty. A successful confirmation returns `Booking("booking-" + token, seatId, customerId, token)`. That exact confirmation returns the same booking on every retry, even after the old deadline. A confirmed seat cannot be held again. Return an unmodifiable booking snapshot.

Example: Alice holds S until 10:00:30. At 10:00:10 her retry keeps that deadline. At 10:00:30 her confirmation fails. Bob can now obtain a new hold. Alice's old token cannot confirm Bob's hold. Bob's confirmation returns one stable booking.

Tests: exact expiry, one nanosecond before expiry, same-owner retry, wrong owner, wrong seat, wrong token, replacement hold, confirmation replay, two concurrent customers, invalid token supplier.

### Design follow-up

Failure trace: booking commits and its response is lost. Design question: compare a conditional database update with a Redis-assisted hold; identify the authoritative store. Change: add cancellation without allowing an old confirmation retry to create a second booking.

### After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b02--reservations) · [Detailed solution](../../solutions/b02-last-seat-reservations.md) · [Reference implementation](../src/main/java/training/day08/solution/reservations/ReservationBook.java) · [Reference check](../src/test/java/training/day08/solution/reservations/ReservationBookReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=ReservationBookReferenceCheck test`.

## B11 — Appointment-booking transfer

Goal: apply B02 without copying its state machine.

Reuse [`ReservationBook`](../src/main/java/training/day08/exercise/reservations/ReservationBook.java) and its exact API. Write tests under `src/test/java/training/day08/exercise/reservations/`.

Core: 20 minutes. A resource ID identifies one clinician and one fixed slot, such as `clinician-7@2026-02-03T09:00Z`. The customer ID identifies the authenticated patient. Slots do not overlap in this bounded model.

### Task

Use the B02 implementation with two slot IDs as the known resources. Write appointment-specific tests using the existing constructor and methods. Test that two patients cannot reserve the same slot, but different slots can be reserved independently. Repeat a hold request, confirm with the wrong patient, let a hold expire, and retry a successful confirmation. Preserve the [B02 contract](#b02--last-seat-reservations) for outputs and exceptions.

Example: patient A holds 09:00; patient B gets empty for 09:00 but can hold 09:30. Both valid confirmations return different stable booking IDs.

### Design follow-up

Failure trace: the patient sees a timeout after confirmation. Design question: which identity and token must the retry carry? Change: appointments now have variable lengths. Explain why a unique slot key alone cannot prevent overlapping appointments.

### After your attempt

Record your result in the [review](../../REVIEW.md) first.

The reference check includes an appointment-specific case.

[Hints](../../HINTS.md#b11--appointment-transfer) · [Detailed solution](../../solutions/b11-appointment-booking-transfer.md) · [Reference implementation](../src/main/java/training/day08/solution/reservations/ReservationBook.java) · [Reference check](../src/test/java/training/day08/solution/reservations/ReservationBookReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=ReservationBookReferenceCheck test`.

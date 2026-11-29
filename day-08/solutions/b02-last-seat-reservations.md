# B02 — Last-seat reservations

## Model holds and bookings separately

Keep the known seats, current holds, confirmed bookings and issued tokens. Keep the hold and confirmation decisions under one lock and sample the clock inside each decision.

1. A hold request returns empty for a booked seat. For a live hold, the owner gets the same token and deadline and any other customer gets empty.
2. A free or expired hold can be replaced. Calculate the new deadline and validate the fresh token before changing state. The token must be non-blank and must never repeat.
3. Look for an existing booking before applying the hold expiry check. An exact confirmation retry returns that booking. For a new confirmation, require the current seat, owner and token while `now < expiresAt`. Store the booking and remove the hold together.

## Trace the deadline

Alice holds S until `10:00:30Z`. At `10:00:29.999999999Z`, she can still confirm with the current token. In a fresh run, at exactly `10:00:30Z`, the same confirmation returns empty. Bob can acquire a replacement with a new token. Alice's token cannot confirm Bob's hold. After Bob confirms, he can retry his exact confirmation at any later time and receive the same booking ID.

Use a controlled clock and deterministic tokens. Test the two sides of expiry separately. Race two customers for the last unheld seat and assert one live hold. Force the token supplier to repeat a prior token and assert that the failure does not install a replacement.

## Explain recovery and cancellation

Map lookups are expected O(1). Copying the bookings snapshot costs O(b) for b bookings. A durable design can use a row lock or conditional update on the seat to combine the expiry, owner and token checks with the booking write. A cache can assist reads, while the authoritative store decides who can book. If cancellation becomes possible, keep the original token and cancelled outcome for retry. A new hold needs a new identity so an old confirmation cannot recreate the booking.

## Reference

[Exercise brief](../java/exercises/b02-b11-reservations-and-appointments.md#b02--last-seat-reservations) · [Reference implementation](../java/src/main/java/training/day08/solution/reservations/ReservationBook.java) · [Reference check](../java/src/test/java/training/day08/solution/reservations/ReservationBookReferenceCheck.java)

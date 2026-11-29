# Spring — Transfer HTTP mapping

## Keep the controller focused on HTTP

Let Spring bind the required `Idempotency-Key` and parse and validate the request body. Create a `TransferService.Command` from the two accounts and amount. Pass the header unchanged. Use the injected service instance so repeated requests share the registry.

Call `submit` once. Return the service's transfer with HTTP 201 for a new entry or HTTP 200 for an exact replay. Validation failures from the service reach `ApiExceptionHandler` and return HTTP 400. Conflicting valid parameters under an existing key return HTTP 409. Spring handles a missing required header and malformed or invalid body with HTTP 400.

## Verify binding, validation and replay

| Request sequence using key `request-123` | Expected result |
| --- | --- |
| Invalid amount, then a valid request | 400, then 201 with a transfer ID |
| Repeat the same valid request | 200 with the same transfer ID and body |
| Change the amount to another valid value | 409 |
| Repeat the original valid request again | 200 with the original body |

Exercise missing and blank headers separately. A missing header is caught during binding. A blank or overlong key can reach the service and fail validation there. Use MockMvc with the learner controller and the supplied service and advice for the learner tests. The reference check uses an isolated Spring context with the reference controller wired to the same types of components.

## Explain the lost response

If a 201 response is lost, a retry in the same process returns the registered result. The registry models request registration. It keeps no durable balance changes. Across a process restart, retain a unique key in the relevant caller scope, the original parameters or a fingerprint, and the response identity. Write those with the operation's durable effect in one transaction. Keep the same validation and conflict distinction so rejected attempts can use their key for a later valid request.

## Reference

[Exercise brief](../spring/idempotent-transfer-http-mapping.md) · [Reference implementation](../spring/src/main/java/training/day08/spring/solution/ReferenceTransferController.java) · [Reference check](../spring/src/test/java/training/day08/spring/solution/TransferControllerReferenceCheck.java)

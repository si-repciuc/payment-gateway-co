# Payment Gateway Challenge

This is the Java version of the Payment Gateway challenge.

## Requirements

- JDK 17
- Docker

## Running the application

Start the supplied bank simulator:

```bash
docker-compose up
```

Then run the gateway:

```bash
./gradlew bootRun
```

The gateway runs on `http://localhost:8090` and the bank simulator runs on
`http://localhost:8080`.

OpenAPI/Swagger UI is available at:

`http://localhost:8090/swagger-ui/index.html`

## API

### Process a payment

`POST /payment`

A successful bank call creates and stores a payment. The response status is:

- `Authorized` when the acquiring bank authorizes the payment.
- `Declined` when the acquiring bank declines the payment.
- `Rejected` with HTTP `400` when the gateway rejects invalid input before calling the bank.

If the acquiring bank is unavailable, the gateway returns HTTP `503` and does not create a payment.

### Retrieve a payment

`GET /payment/{id}`

Returns the stored payment or HTTP `404` when the payment ID does not exist.

## Design decisions and assumptions

- Supported currencies are `GBP`, `USD`, and `EUR`.
- Currency input is case-insensitive and is normalized to uppercase before being sent to the bank or stored.
- Currency metadata is represented as reference data behind `CurrencyRepository`, which is in-memory for this exercise and could be replaced by a database-backed implementation.
- Amounts are represented as integer minor units using `Long`; for example, GBP 10.50 is supplied as `1050`.
- Amounts must be greater than zero.
- A card expiring in the current month is considered valid.
- The full card number and CVV exist only in the incoming request and the request to the acquiring bank.
- The full card number and CVV are never persisted. Only the last four card digits are retained with the payment.
- The supplied `PaymentsRepository` remains in-memory as allowed by the challenge.
- Bank-specific request/response models are kept separate from the merchant-facing API models so changes to the external bank contract do not leak into the gateway API.

## Testing

Run the normal test suite:

```bash
./gradlew test
```

Run the Testcontainers integration tests:

```bash
./gradlew integrationTest
```

Run the full verification suite:

```bash
./gradlew check
```

The integration tests require Docker and start the supplied Mountebank bank simulator in Testcontainers.

The tests are split across:

- Request validation and repository tests.
- Service tests using the real in-memory validator/repositories with the external `BankClient` mocked.
- Controller tests using `MockMvc`.
- `BankClientIntegrationTest`, which verifies authorized, declined, and unavailable-bank behaviour against Mountebank.
- `PaymentGatewayIntegrationTest`, which verifies a complete POST -> bank -> store -> GET flow.

## Postman

A Postman collection is available at:

`postman/payment-gateway-postman-collection.json`

It contains requests for authorized, declined, rejected, bank-unavailable, and payment-retrieval scenarios.

## Template structure

- `src/main` - Spring Boot application.
- `src/test` - fast unit/component tests.
- `src/integrationTest` - Testcontainers integration tests.
- `imposters` - supplied bank simulator configuration.
- `postman` - manual API test collection.

The supplied `imposters` and `.editorconfig` files have not been changed.

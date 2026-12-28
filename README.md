# Ecommerce

A simple Amazon-style e-commerce API built with Spring Boot. Data is kept in memory, so it resets when the app restarts.

## Technologies

- Java 17
- Spring Boot (Web, Validation)
- Lombok
- Maven

## Run

```bash
./mvnw spring-boot:run
```

The API runs on `http://localhost:8080/api/v1/ecommerce`.

## Class Diagram

![Class diagram](diagrams/class-diagram.png)

## Endpoints

Each of `/product`, `/category`, `/merchant`, `/merchant-stock` and `/user` has:

| Method | Path |
|---|---|
| GET | `/get` |
| POST | `/add` |
| PUT | `/update/{id}` |
| DELETE | `/delete/{id}` |

### Stock and buying

| Method | Path | Description |
|---|---|---|
| PUT | `/merchant-stock/add-stock/{productId}/{merchantId}/{amount}` | Add more stock |
| PUT | `/user/buy/{userId}/{productId}/{merchantId}` | Buy a product |

### Extra endpoints

| Method | Path | Description |
|---|---|---|
| PUT | `/user/return/{userId}/{productId}/{merchantId}` | Return a bought product and get back the price paid |
| GET | `/user/order-summary/{userId}` | Bought products with quantity, price paid and total |
| PUT | `/user/review/{userId}/{productId}/{rating}` | Rate a bought product from 1 to 5, once per user |
| PUT | `/user/send-balance/{senderId}/{receiverId}/{amount}` | Send balance to another user |
| PUT | `/merchant-stock/transfer/{productId}/{fromMerchantId}/{toMerchantId}/{amount}` | Move stock between merchants, the sender keeps at least 11 |
| GET | `/product/cheaper/{productId}` | The cheapest product in the same category |
| GET | `/merchant/earnings/{merchantId}` | Merchant sales after a 10% store fee |
| PUT | `/merchant-stock/refill/{merchantId}` | Refill products under 20 units back to 50 |

## Example

`POST /product/add`

```json
{
  "id": "p1",
  "name": "iPhone",
  "price": 3000,
  "categoryId": "c1"
}
```

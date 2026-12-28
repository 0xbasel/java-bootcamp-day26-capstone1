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
| GET | `/product/delivery/{productId}/{quantity}` | Delivery fee, free for orders of 200 or more |
| PUT | `/user/gift-card/{senderId}/{receiverId}/{amount}` | Send balance to another user |
| PUT | `/user/reload/{userId}/{amount}` | Reload balance, 5% bonus for 100 or more |
| PUT | `/user/refund/{userId}/{productId}/{merchantId}` | Refund a bought product |
| PUT | `/user/exchange/{userId}/{oldProductId}/{newProductId}/{merchantId}` | Exchange a bought product for another one |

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

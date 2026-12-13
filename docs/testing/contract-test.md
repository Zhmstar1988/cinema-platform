# 契约测试 (Consumer Driven)

## 1. 场景: order-service 调用 ticket-service

```java
// ticket-service 提供方 (Producer) API:
@RestController
class TicketController {
    @PostMapping("/reserve")
    public Result<Void> reserve(@RequestBody ReserveCmd cmd) { ... }
}

// order-service 消费方 (Consumer) Contract:
@SpringBootTest
@AutoConfigureStubRunner(ids = "com.cinema:ticket-service:+:stubs")
class TicketClientContractTest {
    @Test
    void reserve_seat_contract() {
        // StubRunner 加载 ticket-service 生成的 stub
        orderService.createOrder(...); // 内部调用 ticket.reserve → Stub 返回 OK
    }
}
```

## 2. Pact DSL (备选)

```java
@Pact(provider = "ticket-service", consumer = "order-service")
public PactFragment reserveSeatPact(ConsumerPactBuilder consumerPactBuilder) {
    return consumerPactBuilder.given("座位A1可售")
        .uponReceiving("reserve A1")
        .path("/api/ticket/reserve").method("POST")
        .willRespondWith().status(200)
        .body("{\"code\":200,\"data\":null}")
        .toFragment();
}
```

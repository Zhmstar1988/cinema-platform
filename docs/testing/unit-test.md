# 单元测试

## 1. JUnit 5 + Mockito 模板

```java
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderMapper orderMapper;
    @Mock private TicketClient ticketClient;
    @InjectMocks private OrderService orderService;

    @Test
    @DisplayName("创建订单 - 正常流程")
    void createOrder_success() {
        CreateOrderCmd cmd = CreateOrderCmd.builder()
            .userId(1L).screeningId(100L).seatCodes(Arrays.asList("A1","A2")).build();
        when(orderMapper.insert(any())).thenReturn(1);
        when(ticketClient.reserveSeats(anyLong(), anyList())).thenReturn(true);

        OrderDO result = orderService.createOrder(cmd);

        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());
        verify(orderMapper).insert(any());
    }

    @Test
    @DisplayName("创建订单 - Seata AT 回滚")
    void createOrder_seataRollback() {
        when(ticketClient.reserveSeats(anyLong(), anyList()))
            .thenThrow(new RuntimeException("Seata Rollback!"));
        assertThrows(Exception.class, () -> orderService.createOrder(...));
    }
}
```

## 2. AssertJ 断言

```java
assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
assertThat(orders).hasSize(3).extracting(Order::getUserId).containsExactlyInAnyOrder(1L,2L,3L);
assertThatThrownBy(() -> orderService.createOrder(...))
    .isInstanceOf(BizException.class)
    .hasMessageContaining("库存不足");
```

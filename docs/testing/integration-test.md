# 集成测试

## 1. Testcontainers

```java
@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
class MovieServiceIntegrationTest {

    @Container private static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0.33")...
    @Container private static final GenericContainer<?> REDIS = new GenericContainer<>("redis:7").withExposedPorts(6379)...

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry reg) {
        reg.add("spring.datasource.url", MYSQL::getJdbcUrl);
        reg.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
    }

    @Test
    void createMovie_endToEnd() {
        // 真实 DB + 真实 Redis + 真实 Service
    }
}
```

## 2. Seata AT 集成测试

```java
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DirtiesContext(classMode = ClassMode.AFTER_CLASS)
class OrderServiceSeataTest {

    // @GlobalTransactional 真实验证 undo_log 写入和回滚
    @GlobalTransactional
    @Test
    void orderCreateSeataRollback() {
        orderService.createOrder(...);
        throw new RuntimeException("触发全局回滚");  // 验证 undo_log 生效
    }
}
```

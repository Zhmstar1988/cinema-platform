# 测试策略总览

## 1. 金字塔测试体系

```
               ┌──────────────┐
               │ E2E 端到端    │ ← 5% 时间: 浏览器自动化 + Gatling
               │ (Playwright) │
              ─┤              ├─
               │ 契约测试      │ ← 15% 时间: Spring Cloud Contract
               │ (Consumer)   │
              ─┤              ├─
               │ 集成测试      │ ← 30% 时间: Testcontainers
               │ (@SpringBootTest)
              ─┤              ├─
               │ 单元测试      │ ← 50% 时间: JUnit5 + Mockito
               │               │
               └──────────────┘
```

## 2. 覆盖率目标

| 层级 | 目标 | 手段 |
|------|------|------|
| Service | 80% | JUnit5 + Mockito |
| Controller | 70% | MockMvc + WireMock |
| 集成 | - | Testcontainers MySQL/Redis/RMQ |
| 契约 | - | Spring Cloud Contract Pact DSL |
| E2E | 核心链路覆盖 | Playwright + Gatling |

## 3. 测试金字塔 vs 成本

| 类型 | 速度 | 成本 | 维护 |
|------|------|------|------|
| 单元 | ms 级 | 0 | 低 |
| 集成 | s 级 | Testcontainers | 中 |
| 契约 | s 级 | WireMock | 中 |
| E2E | min 级 | Selenium/Docker | 高 |
| 压测 | min 级 | Gatling | 中 |
| Chaos | 长时 | Chaos Mesh | 高 |

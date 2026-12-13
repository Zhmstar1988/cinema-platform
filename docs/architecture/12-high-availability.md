# 12 - 高可用与容灾

## 1. SLA 目标

```
整体 SLA:   99.95%     → 年宕机 < 4.38 小时
核心交易 SLA: 99.99%   → 年宕机 < 52 分钟
数据 RPO:   0          → 零数据丢失
服务 RTO:   < 30s      → Pod 自动拉起
```

## 2. 四层容灾

```
L1: Pod 级
    Deployment + liveness/readiness/startup 探针
    Istio Sidecar 自动注入
    PodDisruptionBudget (minAvailable=1)

L2: 节点级
    HPA (CPU 55% 阈值)
    Kubernetes Service 自动摘除故障节点

L3: AZ 级
    3 AZ 部署 (华东 3 个可用区)
    PodAntiAffinity 跨 AZ 打散
    Redis Cluster 6 节点 (2/AZ)
    MySQL 主从跨 AZ 同步

L4: Region 级
    3 Region (east/south/west)
    ArgoCD 多集群同步
    Istio 跨 Region 流量切换
    全局 DNS 智能解析
```

## 3. 核心交易服务特殊处理

order-service:
- 副本数 min 8, max 80
- CPU 阈值 55% (其他 70%)
- PeerAuthentication STRICT (强制 mTLS)
- PDB maxUnavailable 2
- PodAntiAffinity 严格打散

payment-service:
- 冷备实例 + WAL 预写
- Seata AT undo_log 异步清理

## 4. 紧急停服开关 (ops-service)

```java
@RestController
@RequestMapping("/api/ops")
public class OpsController {
    // POST /api/ops/emergency-stop {service: "order-service", reason: "数据库异常"}
    // → 更新 Nacos Sentinel 规则: order-service 所有接口熔断 OPEN
    // → Redis 设置 EMERGENCY_STOP:{service} = 1
    // → 所有下游 Feign Client 检查 → 返回降级响应
    // → 返回当前熔断状态
}
```

## 5. 灰度发布策略

```
Canary / 金丝雀 (x-gray-tag):
  1. Gateway 读取 header x-gray-tag
  2. Istio VirtualService header routing:
     - x-gray-tag: gray → 路由到 subset=gray (新代码 10%)
     - default → 路由到 subset=stable (旧代码 90%)
  3. 灰度观察 30min → 自动/手动全量
  4. 回滚: kubectl rollout undo deploy/cinema-order
```

## 6. 故障演练 (Chaos)

- Chaos Mesh: 注入 Pod crash / 网络 partition / CPU 100% / Disk fill
- 演练目标:
  - Pod crash → 30s 内自动恢复
  - Node down → 自动迁移 + 流量切换
  - Redis 节点 down → Cluster Failover < 10s
  - MySQL 主节点 down → Semi-Sync 切换 < 30s

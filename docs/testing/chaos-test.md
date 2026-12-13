# 混沌工程测试 (Chaos)

## 1. Chaos Mesh 场景

| 实验 | 注入 | 验证 |
|------|------|------|
| Pod Crash | order-service pod kill | HPA 30s 拉起 |
| Node Down | 节点 cordon + drain | 流量自动切换到其他 node |
| Redis 分区 | Network Chaos | Sentinel 熔断 + 降级 |
| MySQL 慢查询 | IO Chaos 延迟 1s | Sentinel 熔断 + 本地缓存 |
| RocketMQ 积压 | Stop broker | DLQ + 告警 |
| CPU 100% | Stress CPU 2核 | HPA 自动扩容 |

## 2. 注入命令

```bash
# Pod crash
kubectl apply -f - <<EOF
apiVersion: chaos-mesh.org/v1alpha1
kind: PodChaos
metadata: { name: pod-kill-order }
spec:
  selector: { namespaces: [cinema-system], labelSelectors: { app: order-service } }
  mode: one
  action: pod-kill
EOF
```

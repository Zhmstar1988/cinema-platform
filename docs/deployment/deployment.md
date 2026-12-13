# 部署指南

## 1. 三环境架构

```
DEV   (本地)   docker-compose -f infra/docker/docker-compose.yml up
DEV   (集群)   helm install cinema deploy/helm/cinema-platform -f values-dev.yaml
STAGING       helm install cinema deploy/helm/cinema-platform -f values-staging.yaml
PROD (3Region) ArgoCD GitOps → helm upgrade cinema -f values-prod.yaml
```

## 2. 本地部署 (10min)

```bash
cd cinema-platform
cp infra/docker/.env.example infra/docker/.env

# 1. 启动基础设施
docker compose -f infra/docker/docker-compose.yml up -d nacos sentinel seata mysql redis-1 redis-2 redis-3 rmqnamesrv rmqbroker-a es

# 2. 上传 Nacos 8 共享配置
for f in infra/nacos/shared-configs/*.yml; do
    curl -X POST "http://127.0.0.1:8848/nacos/v1/cs/configs" \
        -d "dataId=$(basename $f)&group=CINEMA_GROUP&type=yaml&content=$(cat $f | base64 -w 0)"
done

# 3. 初始化 DB
mysql -uroot -proot cinema_movie < db/schema-init.sql

# 4. 启动微服务
scripts/deploy-local.sh

# 5. 验证
scripts/smoke.sh
```

## 3. K8s 部署

```bash
# 安装 Istio
istioctl install --set profile=default --skip-setup=true

# 部署
scripts/helm-install.sh prod

# 验证
kubectl get pods -n cinema-system -w
kubectl logs -f deploy/cinema-order-service -n cinema-system
```

## 4. ArgoCD GitOps

```yaml
# argocd sync
argocd app sync cinema-platform --wait --timeout 300
argocd app get cinema-platform --refresh
```

## 5. 常见问题排查

| 问题 | 排查命令 | 常见原因 |
|------|---------|---------|
| Pod CrashLoop | kubectl logs -f pod-xxx | DB/Redis 未就绪 / Config 缺失 |
| Nacos 注册失败 | curl 127.0.0.1:8848/nacos/v1/console/health | Nacos 挂了 |
| Seata RM 无 undo_log | grep "branch register" 日志 | Seata Server 未启动 |
| Redis Lua 失败 | redis-cli EVAL "..." 2 ... | KEY 参数错位 |
| ES 同步延迟 | search-service 日志 | Outbox CDC 消费堆积 |
| Sentinel 规则未生效 | Sentinel Dashboard → Flow Rule | 规则 push 到错误 namespace |

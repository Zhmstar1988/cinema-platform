#!/bin/bash
# cinema-platform deploy-local.sh
# 启动所有中间件 + 12微服务 (开发环境)
set -e
cd "$(dirname "$0")/.."

echo "=== Cinema Platform Local Deploy ==="
echo "[1/4] Starting infrastructure via docker-compose..."
docker compose -f infra/docker/docker-compose.yml up -d nacos sentinel seata mysql redis-1 redis-2 redis-3 rmqnamesrv rmqbroker-a es

echo "[2/4] Waiting for infrastructure to be ready..."
sleep 30

echo "[3/4] Initializing Nacos shared configs..."
for f in infra/nacos/shared-configs/*.yml; do
    curl -s -X POST "http://127.0.0.1:8848/nacos/v1/cs/configs" \
        -d "dataId=$(basename $f)&group=CINEMA_GROUP&tenant=&type=yaml&content=$(cat $f | base64 -w 0)" \
        >/dev/null && echo "  Uploaded: $(basename $f)" || echo "  Failed: $(basename $f)"
done

echo "[4/4] Starting microservices..."
cd apps
for svc in gateway auth user cinema movie screening order payment ticket search notification ops; do
    echo "  Building & starting $svc..."
    (cd $svc && nohup mvn spring-boot:run -Dspring-boot.run.profiles=dev > /tmp/$svc.log 2>&1 &) || true
done

echo "=== Deployed! ==="
echo "Gateway: http://127.0.0.1:8080"
echo "Nacos:   http://127.0.0.1:8848/nacos"
echo "Sentinel: http://127.0.0.1:8858"
echo "API Docs: http://127.0.0.1:8080/doc.html"
echo "Logs: tail -f /tmp/*.log"

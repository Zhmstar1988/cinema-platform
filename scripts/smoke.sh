#!/bin/bash
# cinema-platform smoke.sh
# Quick health check for all services
BASE_URL=${BASE_URL:-http://127.0.0.1:8080}
TIMEOUT=5
cd "$(dirname "$0")/.."

echo "=== Cinema Platform Smoke Test ==="

services=(auth user cinema movie screening order payment ticket search notification ops)
all_ok=true

for svc in "${services[@]}"; do
    port=$((8080 + $i + 1))
    url="$BASE_URL/api/$svc/actuator/health"
    code=$(curl -s -o /dev/null -w "%{http_code}" --connect-timeout $TIMEOUT $url 2>/dev/null || echo "000")
    if [ "$code" = "200" ]; then
        echo "  [OK] $svc ($code)"
    else
        echo "  [FAIL] $svc ($code)"
        all_ok=false
    fi
done

# Test gateway routes
echo ""
echo "Testing Gateway routes:"
curl -s -o /dev/null -w "  Auth login endpoint: %{http_code}\n" --connect-timeout 3 "$BASE_URL/api/auth/login"
curl -s -o /dev/null -w "  Movie list endpoint: %{http_code}\n" --connect-timeout 3 "$BASE_URL/api/movie/list"

$all_ok && echo "=== All services healthy ===" || echo "=== Some services DOWN ==="

#!/bin/bash
# cinema-platform helm-install.sh
# Install / Upgrade via Helm
set -e
ENV=${1:-dev}
NAMESPACE=${NAMESPACE:-cinema-system}
HELM_RELEASE=${HELM_RELEASE:-cinema}
cd "$(dirname "$0")/.."

VALUES_FILE="deploy/helm/cinema-platform/values/values-$ENV.yaml"
if [ ! -f "$VALUES_FILE" ]; then
    echo "values file not found: $VALUES_FILE"
    exit 1
fi

echo "=== Helm install $HELM_RELEASE ENV=$ENV ==="
helm upgrade --install $HELM_RELEASE deploy/helm/cinema-platform \
    --namespace $NAMESPACE --create-namespace \
    -f deploy/helm/cinema-platform/values.yaml \
    -f "$VALUES_FILE" \
    --set global.imageTag=$ENV \
    --wait --timeout 300s

echo "=== Helm install done ==="
kubectl get pods -n $NAMESPACE -l app.kubernetes.io/instance=$HELM_RELEASE -w &

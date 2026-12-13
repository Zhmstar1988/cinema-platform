#!/bin/bash
# cinema-platform k8s-apply.sh
# Apply K8s manifests per environment
set -e
ENV=${1:-dev}
NAMESPACE=${NAMESPACE:-cinema-system}
cd "$(dirname "$0")/.."

echo "=== Applying K8s manifests for ENV=$ENV ==="
kubectl create namespace $NAMESPACE --dry-run=client -o yaml | kubectl apply -f -

echo "[1/3] Applying Istio resources..."
kubectl apply -f deploy/istio/istio-operator.yaml || true
kubectl apply -f deploy/istio/traffic/ -R
kubectl apply -f deploy/istio/networking/ -R
kubectl apply -f deploy/istio/security/ -R

echo "[2/3] Applying K8s base resources..."
kubectl apply -f deploy/k8s/base/ -R

echo "[3/3] Applying overlay for $ENV..."
kubectl apply -f deploy/k8s/overlays/$ENV/ -R

echo "=== Done ==="
kubectl get pods -n $NAMESPACE

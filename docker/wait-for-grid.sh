#!/bin/sh
# Blocks until the Selenium Grid reports ready (hub up AND at least one node registered).
URL="${1:-http://localhost:4444}"
for i in $(seq 1 60); do
  if curl -sf "$URL/status" | grep -Eq '"ready": ?true'; then
    echo "Grid is ready"
    exit 0
  fi
  echo "Waiting for grid ($i/60)..."
  sleep 2
done
echo "Grid did not become ready in time"
exit 1

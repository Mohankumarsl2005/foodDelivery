#!/usr/bin/env bash
# Creates the Kafka topics used by the platform (idempotent).
# Inside the docker network:  ./topics.sh kafka:9092
# From the host:              ./topics.sh localhost:9092
set -euo pipefail

BOOTSTRAP="${1:-localhost:9092}"
KAFKA_BIN="/opt/kafka/bin"

for topic in order-created payment-events fooddelivery-health-check; do
  "$KAFKA_BIN/kafka-topics.sh" \
    --bootstrap-server "$BOOTSTRAP" \
    --create --if-not-exists \
    --topic "$topic" \
    --partitions 3 \
    --replication-factor 1
  echo "topic ready: $topic"
done

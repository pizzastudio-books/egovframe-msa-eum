#!/bin/bash
# 브로커에 항목을 만든다. 19.3절.
#
# 매니페스트에는 브로커를 세우는 규칙만 있고 그 안에 무엇을 만들지는 없다.
# 스키마를 넣는 init-db.sh 와 같은 자리다. 클러스터를 새로 만들 때마다 한 번 실행한다.
#
#   ./init-broker.sh [네임스페이스]
NS=${1:-waterbill}
kubectl exec waterbill-broker-0 -n "$NS" -- \
  /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 \
  --create --if-not-exists --topic waterbill.payment \
  --partitions 3 --replication-factor 1

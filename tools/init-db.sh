#!/bin/bash
# 클러스터 안 데이터베이스에 스키마와 시드를 넣는다.
#
# 서버에서 하던 것과 같다. 설치 안내서 4~5단계에서 psql 로 적용하던 그 파일이다.
# 쿠버네티스가 이것을 대신해 주지 않는다. 매니페스트에는 오브젝트를 만드는 규칙만 있고,
# 그 안에 무엇을 넣을지는 없다.
#
# 한 번만 실행한다. 데이터가 이미 있으면 아무것도 하지 않는다.
#
#   ./init-db.sh [네임스페이스]

NS=${1:-waterbill}
SQL_DIR="$(cd "$(dirname "$0")/../src/main/resources/sql" && pwd)"
POD=waterbill-db-0

kubectl wait --for=condition=ready pod/$POD -n "$NS" --timeout=180s > /dev/null || {
    echo "데이터베이스 파드가 준비되지 않았습니다."; exit 1; }

already=$(kubectl exec -n "$NS" $POD -- psql -U waterbill -d waterbill -tAc \
    "select count(*) from information_schema.tables where table_name='tb_cust'" 2>/dev/null)
if [ "$already" = "1" ]; then
    echo "이미 들어 있습니다. 아무것도 하지 않습니다."
    exit 0
fi

for f in 01-schema.sql 02-seed.sql; do
    echo "넣는 중 $f"
    kubectl exec -i -n "$NS" $POD -- psql -U waterbill -d waterbill -q < "$SQL_DIR/$f" || exit 1
done

kubectl exec -n "$NS" $POD -- psql -U waterbill -d waterbill -tAc \
    "select '수용가 '||count(*) from tb_cust" 2>/dev/null
echo "끝났습니다."

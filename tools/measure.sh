#!/bin/bash
# 배포 중단을 재는 스크립트.
#
# 요금 조회 화면에 0.2초 간격으로 요청을 보내면서, 그동안 몇 건이 실패하는지 센다.
# 실패는 두 가지다 — 연결이 거부되는 것과 500 이 오는 것. 둘을 갈라 센다.
#
#   ./measure.sh <초> <주소> <요청 간격>
#
# 이 책의 모든 부에서 같은 스크립트로 잰다. 눈금이 같아야 부끼리 대조할 수 있다.

SEC=${1:-60}
URL=${2:-http://localhost:8080/waterbill/bill/inquiry}
INTERVAL=${3:-0.2}

total=0; ok=0; refused=0; error=0
declare -a CODES
start=$(date +%s)
end=$((start + SEC))

while [ $(date +%s) -lt $end ]; do
    total=$((total + 1))
    code=$(curl -s -o /dev/null -w '%{http_code}' --max-time 5 "$URL" 2>/dev/null)
    echo "$code" >> "${CODE_LOG:-/dev/null}"
    case "$code" in
        200) ok=$((ok + 1)) ;;
        000) refused=$((refused + 1)) ;;
        *)   error=$((error + 1)) ;;
    esac
    sleep $INTERVAL
done

echo "잰 시간   ${SEC}초"
echo "보낸 요청 ${total}건"
echo "정상      ${ok}건"
echo "접속 거부 ${refused}건"
echo "오류 응답 ${error}건"
echo "실패 합계 $((refused + error))건"
if [ -n "$CODE_LOG" ] && [ -f "$CODE_LOG" ]; then
    echo "응답 코드별"
    sort "$CODE_LOG" | uniq -c | sort -rn | sed 's/^/  /'
fi

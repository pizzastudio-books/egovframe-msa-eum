#!/bin/bash
# 지금 쓰는 배포 절차. 운영에서 하는 것과 같다.
#
#   1. 톰캣을 내린다
#   2. war 를 바꾼다
#   3. 톰캣을 올린다
#   4. 화면이 뜰 때까지 기다린다
#
# 내리고 올리는 사이에 요금 조회가 안 된다. 그 시간을 측정한다.

CATALINA=${CATALINA_HOME:-/tmp/wb/apache-tomcat-8.5.100}
WAR=${1:?war 경로가 없습니다}
URL=${2:-http://localhost:8080/waterbill/bill/inquiry}

start=$(date +%s.%N)

$CATALINA/bin/shutdown.sh > /dev/null 2>&1
# 포트가 실제로 닫힐 때까지 기다린다. shutdown.sh 는 바로 돌아온다.
for i in $(seq 1 60); do
    lsof -ti :8080 > /dev/null 2>&1 || break
    sleep 0.5
done

rm -rf "$CATALINA/webapps/waterbill"
cp "$WAR" "$CATALINA/webapps/"
$CATALINA/bin/startup.sh > /dev/null 2>&1

# 화면이 200 으로 응답할 때까지 기다린다
for i in $(seq 1 240); do
    code=$(curl -s -o /dev/null -w '%{http_code}' --max-time 3 "$URL" 2>/dev/null)
    [ "$code" = "200" ] && break
    sleep 0.5
done

end=$(date +%s.%N)
echo "배포에 걸린 시간 $(echo "$end - $start" | bc)초"

#!/bin/sh
# 배치 하나만 실행하고 끝난다. 11.3절에서 만들었다.
#
# 톰캣을 거치지 않는다. WAR 안에 풀려 있는 클래스와 라이브러리를 그대로 쓴다.
# 배치용 이미지를 따로 만들지 않는다. 폐쇄망 반입 품목이 늘지 않게 하려는 것이다(5.4절).
#
#   run-batch.sh READING_CLOSE 202607
set -e

APP=/usr/local/tomcat/webapps/waterbill
if [ ! -d "$APP/WEB-INF/classes" ]; then
    # 톰캣이 한 번도 안 떴으면 war 가 안 풀려 있다. 여기서 푼다.
    mkdir -p "$APP"
    cd "$APP" && jar xf /usr/local/tomcat/webapps/waterbill.war
fi

exec java $CATALINA_OPTS \
    -cp "$APP/WEB-INF/classes:$APP/WEB-INF/lib/*" \
    kr.go.waterbill.batch.BatchRunner "$@"

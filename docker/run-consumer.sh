#!/bin/sh
# 브로커에서 사건을 받는 파드. 19.3절에서 만들었다.
#
# 배치 실행기와 구조가 같다. 톰캣을 안 거치고 WAR 안의 클래스를 그대로 쓴다.
# 다른 점은 끝나지 않고 계속 돈다는 것이다.
set -e

APP=/usr/local/tomcat/webapps/waterbill
if [ ! -d "$APP/WEB-INF/classes" ]; then
    mkdir -p "$APP"
    cd "$APP" && jar xf /usr/local/tomcat/webapps/waterbill.war
fi

exec java $CATALINA_OPTS \
    -cp "$APP/WEB-INF/classes:$APP/WEB-INF/lib/*" \
    kr.go.waterbill.event.EventRunner "$@"

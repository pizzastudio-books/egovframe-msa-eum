# 전자서명 서비스 이미지. 18.2절.
#
# 이 이미지만 아키텍처에 묶인다. libsign.so 가 x86 용으로 빌드된 파일이라
# arm64 노드에서는 안 뜬다. 18.3절에서 태그로 가른다.
#
# 본체 이미지에서는 이 파일과 java.library.path 설정이 빠진다. 본체가
# 아키텍처 제약에서 벗어나는 것이 이 장에서 얻는 것이다.
FROM eclipse-temurin:21-jre-jammy

RUN groupadd -r -g 10002 waterbill && useradd -r -u 10002 -g waterbill waterbill

WORKDIR /app
COPY target/sign-service.jar app.jar

# 서명 모듈. 업체가 새 판을 주면 이 파일만 바뀐다.
# 그때 다시 만드는 것은 이 이미지뿐이고 본체는 그대로다.
RUN mkdir -p /opt/sign/lib
COPY native/libsign.so /opt/sign/lib/

USER 10002
EXPOSE 8080

ENV JAVA_OPTS="-XX:MaxRAMPercentage=70 -Djava.library.path=/opt/sign/lib -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Seoul"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]

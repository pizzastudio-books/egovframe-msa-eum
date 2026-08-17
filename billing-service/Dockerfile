# 요금 산정 서비스 이미지. 16.3절.
#
# 본체 이미지와 다른 곳은 세 가지다.
#   - 톰캣이 없다. 실행 가능 jar 를 그대로 실행한다
#   - 폰트·라이선스·서명 모듈이 없다. 계산에 안 쓴다
#   - 쓰는 폴더가 없다. 읽기 전용 파일 시스템으로 떠도 된다(13.3절)
#
# 처음부터 비루트로 실행한다. 본체는 4.6절에서 바꿨지만 이쪽은 만들 때부터다.
FROM eclipse-temurin:21-jre-jammy

# 사용자 번호를 정해서 만든다. 쿠버네티스의 runAsNonRoot 는 이름이 아니라
# 번호로 확인한다. 이름만 주면 컨테이너가 안 뜬다.
#   container has runAsNonRoot and image has non-numeric user (waterbill)
RUN groupadd -r -g 10001 waterbill && useradd -r -u 10001 -g waterbill waterbill

WORKDIR /app
COPY target/billing-service.jar app.jar

USER 10001
EXPOSE 8080

# 컨테이너 메모리를 보고 힙을 잡는다. JDK 21 은 기본으로 그렇게 한다(4.4절).
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70 -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Seoul"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]

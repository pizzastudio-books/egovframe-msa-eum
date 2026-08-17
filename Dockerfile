# 상수도 요금관리 시스템 이미지
#
# docs/install.md 의 12단계를 그대로 옮긴 것이다. 서버에 손으로 하던 일을
# 여기에 적는다.

# 4.5절에서 판을 올렸다. 톰캣 9 · JDK 17 이다.
# 데비안 계열을 유지한다. 전자서명 모듈이 이 계열에서 만들어졌다(4.2절).
FROM tomcat:9.0-jdk17-temurin-jammy

# 톰캣 기본 화면을 지운다. 운영 서버에도 없다.
RUN rm -rf /usr/local/tomcat/webapps/*

# 설치 안내서 6번 — 첨부 파일 폴더
RUN mkdir -p /data/attach/reading /data/attach/bill /data/attach/temp

# 설치 안내서 7번 — 로그 폴더
RUN mkdir -p /var/log/waterbill

# 설치 안내서 8번 — 한글 폰트
# 없으면 고지서 PDF 에 글자가 네모로 나온다.
RUN mkdir -p /usr/share/fonts/truetype/nanum
COPY native/NanumGothic.ttf /usr/share/fonts/truetype/nanum/

# 설치 안내서 9번 — 리포트 라이선스
RUN mkdir -p /opt/report
COPY native/license.dat /opt/report/

# 설치 안내서 10번 — 전자서명 모듈
# 18.2절에서 서명 모듈을 걷어냈다. 서명은 sign-service 가 한다.
# java.library.path 도 함께 뺐다. 본체가 아키텍처에 안 묶인다.
ENV CATALINA_OPTS="-Dfile.encoding=UTF-8"

# 액세스 로그를 표준 출력으로 내는 설정. 20.2절에서 넣었다.
COPY docker/tomcat/server.xml /usr/local/tomcat/conf/server.xml

# 추적을 남기는 자바 에이전트. 20.3절에서 넣었다.
# 본체 코드는 한 줄도 안 고친다. 기동할 때 붙이는 방식이라 스프링 4.3 에도 걸린다.
COPY native/opentelemetry-javaagent.jar /opt/otel/opentelemetry-javaagent.jar

COPY target/waterbill.war /usr/local/tomcat/webapps/

# 배치 실행 스크립트. 11.3절에서 넣었다. 크론잡 파드가 이것을 부른다.
# 웹과 같은 이미지를 쓴다. 반입 품목이 안 는다.
COPY docker/run-batch.sh /usr/local/bin/run-batch.sh

# 사건을 받는 파드가 부른다. 19.3절에서 넣었다.
COPY docker/run-consumer.sh /usr/local/bin/run-consumer.sh

EXPOSE 8080

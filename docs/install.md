# 설치 안내서

상수도 요금관리 시스템을 서버 한 대에 올리는 절차입니다. 2013년 개통 때 만들고
그 뒤로 고칠 때마다 줄을 더했습니다.

새로 들어온 사람이 이 문서를 보고 개발 환경을 만듭니다. 빠진 것이 있으면 앞사람에게
물어봐야 합니다.

## 1. 자바 설치

JDK 8 이 있어야 합니다. 9 이상에서는 안 돕니다.

```
java -version     # 1.8.0_xxx 가 나와야 합니다
```

## 2. 톰캣 설치

톰캣 8.5 를 씁니다. 9 이상은 확인하지 않았습니다.

```
tar xzf apache-tomcat-8.5.100.tar.gz
```

## 3. 데이터베이스 준비

운영은 오라클 11g 입니다. 개발 노트북에서는 PostgreSQL 16 을 씁니다.

```
docker run -d --name waterbill-db \
  -e POSTGRES_DB=waterbill \
  -e POSTGRES_USER=waterbill \
  -e POSTGRES_PASSWORD='waterbill!2013' \
  -p 15432:5432 postgres:16-alpine
```

## 4. 스키마 만들기

```
psql -h localhost -p 15432 -U waterbill -d waterbill -f src/main/resources/sql/01-schema.sql
```

## 5. 기준 데이터 넣기

```
psql -h localhost -p 15432 -U waterbill -d waterbill -f src/main/resources/sql/02-seed.sql
```

수용가 3,000 명과 최근 24개월 검침·고지가 들어갑니다. 1분쯤 걸립니다.

## 6. 첨부 파일 폴더 만들기

검침 사진과 고지서 PDF 가 여기에 쌓입니다. 없으면 사진을 올릴 때 오류가 납니다.

```
mkdir -p /data/attach/reading
mkdir -p /data/attach/bill
mkdir -p /data/attach/temp
chown -R tomcat:tomcat /data/attach
```

## 7. 로그 폴더 만들기

없으면 톰캣이 뜰 때 로그 파일을 못 열었다는 오류가 나옵니다. 화면은 그래도 뜹니다.

```
mkdir -p /var/log/waterbill
chown tomcat:tomcat /var/log/waterbill
```

## 8. 한글 폰트 넣기

고지서 PDF 에 쓰는 폰트입니다. 없으면 글자가 네모로 나옵니다.

```
mkdir -p /usr/share/fonts/truetype/nanum
cp NanumGothic.ttf /usr/share/fonts/truetype/nanum/
```

## 9. 리포트 라이선스 파일 넣기

```
mkdir -p /opt/report
cp license.dat /opt/report/
```

라이선스 파일은 업체에서 받습니다. 서버 이름이 박혀 있어서 서버를 바꾸면 다시 받아야
합니다.

## 10. 전자서명 모듈 넣기

고지서에 전자서명을 넣을 때 씁니다. 업체에서 받은 파일입니다.

```
mkdir -p /opt/sign/lib
cp libsign.so /opt/sign/lib/
```

톰캣 실행 설정에 경로를 더합니다.

```
export CATALINA_OPTS="$CATALINA_OPTS -Djava.library.path=/opt/sign/lib"
```

모듈이 없으면 서명 없이 고지서가 나갑니다. 로그에만 남습니다.

## 11. 설정 파일 고치기

`src/main/resources/application.properties` 를 서버에 맞게 고칩니다. 데이터베이스
주소와 비밀번호, 연계 주소가 들어 있습니다.

개발과 운영이 같은 파일이라 배포할 때마다 손으로 바꿉니다. 바꾸는 것을 잊으면
개발 데이터베이스를 보게 됩니다. 2019년에 한 번 그런 일이 있었습니다.

## 12. 빌드와 배포

```
mvn clean package -DskipTests
cp target/waterbill.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh
```

<http://localhost:8080/waterbill/> 로 들어갑니다.

배포할 때는 톰캣을 내렸다가 올립니다. 그동안 요금 조회가 안 됩니다. 보통 3분쯤
걸립니다. 민원이 많은 낮에는 하지 않습니다.

## 계정

| 아이디 | 이름 | 권한 |
| --- | --- | --- |
| admin | 시스템관리자 | 관리자 |
| kimjh | 김정훈 | 부과담당 |
| parksy | 박선영 | 수납담당 |
| leemj · jungsw · choidh | 이민재 · 정수원 · 최동현 | 검침원 |

비밀번호는 모두 `waterbill1` 입니다. 개통 때 정한 것을 그대로 쓰고 있습니다.

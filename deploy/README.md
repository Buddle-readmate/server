# 배포 (CD)

develop에 머지되고 CI가 통과하면 `.github/workflows/cd.yml`이 실행된다.

1. 도커 이미지를 빌드해서 Docker Hub에 올린다 (`buddle-server:latest`, `buddle-server:<커밋>`)
2. SSH로 EC2에 접속해 새 이미지를 받고 `buddle-server` 컨테이너를 다시 띄운다
3. 서버가 응답하는지 확인한다

## GitHub Secrets (Settings → Secrets and variables → Actions)

| 이름 | 값 |
|---|---|
| `DOCKERHUB_USERNAME` | Docker Hub 사용자명 |
| `DOCKERHUB_TOKEN` | Docker Hub Access Token (비밀번호 말고 토큰) |
| `EC2_HOST` | EC2 주소 |
| `EC2_USER` | `ubuntu` |
| `EC2_KEY` | PEM 키 내용 전체 (`-----BEGIN ...` 부터 `-----END ...` 까지) |

## 서버 설정 파일

이미지에는 설정 yml이 들어가지 않는다. 서버의 `~/buddle/config/`에 아래 파일을 둔다.
컨테이너는 이 폴더를 읽기 전용으로 연결하고 `dev` 프로필로 실행된다.

```
~/buddle/config/
├── application-dev.yml    # RDS, Redis, CORS 등 (아래 예시)
├── application-jwt.yml    # 운영용 JWT secret (로컬 값 재사용 금지)
├── application-oauth.yml  # 구글·카카오 (redirect-uri는 실제 프론트 주소)
└── application-book.yml   # 카카오 책 검색, 국립중앙도서관 키
```

`application-dev.yml` 예시 (값은 실제 값으로):

```yaml
server:
  forward-headers-strategy: native   # Nginx 뒤에서 https로 인식

spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://<RDS 엔드포인트>:3306/buddle?serverTimezone=Asia/Seoul&characterEncoding=UTF-8
    username: <DB 사용자>
    password: <DB 비밀번호>
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        default_batch_fetch_size: 100
  data:
    redis:
      host: localhost   # EC2의 Redis 컨테이너 (6379 포트가 호스트에 열려 있어야 함)
      port: 6379

cors:
  allowed-origins: <프론트 주소>
```

## 직접 확인 · 되돌리기 (EC2에서)

```bash
docker ps                          # buddle-server 떠 있는지
docker logs -f --tail 100 buddle-server
```

이전 버전으로 되돌리려면 Docker Hub의 이전 `<커밋>` 태그로 다시 띄운다.

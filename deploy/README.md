# 배포 (CD)

develop에 머지되고 CI가 통과하면 `.github/workflows/cd.yml`이 실행된다.
서버 구성은 노션 "서버 인프라 및 배포 환경" 페이지 기준이다.

1. 도커 이미지를 빌드해서 Docker Hub에 올린다 (`buddle-server:latest`, `buddle-server:<커밋>`)
2. SSH로 EC2에 접속해 새 이미지를 받고 `buddle-server` 컨테이너를 다시 띄운다
   - Docker 네트워크 `readmate-network`에 붙어 Redis 컨테이너(`redis:6379`)에 접속
   - `127.0.0.1:8080`으로만 열고, 외부 요청(`https://api.buddle.io.kr`)은 호스트의 Nginx가 넘겨준다
3. 서버가 응답하는지 확인한다. 실패하면 컨테이너 로그를 출력한다

## GitHub Secrets (Settings → Secrets and variables → Actions)

| 이름 | 값 |
|---|---|
| `DOCKERHUB_USERNAME` | Docker Hub 사용자명 |
| `DOCKERHUB_TOKEN` | Docker Hub Access Token (비밀번호 말고 토큰) |
| `EC2_HOST` | EC2 주소 |
| `EC2_USER` | `ubuntu` |
| `EC2_KEY` | PEM 키 내용 전체 (`-----BEGIN` 줄부터 `-----END` 줄까지) |

## 서버 환경변수 파일

이미지에는 설정값이 들어가지 않는다. DB·Redis·JWT·OAuth 같은 값은 서버의 환경변수 파일로 넣는다.

```bash
mkdir -p ~/readmate/server
# deploy/server.env.example 내용을 ~/readmate/server/.env 에 붙여넣고 <> 부분을 실제 값으로 채운다
chmod 600 ~/readmate/server/.env
```

- JWT secret은 운영용으로 새로 만든다 (로컬·CI 값 재사용 금지)
- 구글·카카오 redirect-uri와 CORS는 실제 프론트 주소로 바꾼다
- 값을 바꾼 뒤에는 Actions 탭에서 CD를 수동 실행하면 새 값으로 다시 뜬다

## 직접 확인 (EC2에서)

```bash
sudo docker ps                                 # buddle-server, redis 떠 있는지
sudo docker logs -f --tail 100 buddle-server
```

이전 버전으로 되돌리려면 Docker Hub의 이전 `<커밋>` 태그 이미지로 같은 옵션으로 다시 띄운다.

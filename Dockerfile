# ---------- 1단계: 빌드 ----------
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

# 의존성 캐시: 빌드 설정만 먼저 복사해서 의존성을 받아둔다
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon > /dev/null

# 소스 복사 후 실행 가능한 jar 생성 (테스트는 CI에서 따로 실행)
COPY src src
RUN ./gradlew bootJar --no-daemon -x test

# ---------- 2단계: 실행 ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# root가 아닌 사용자로 실행
RUN useradd --system --create-home spring
USER spring

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080
ENV TZ=Asia/Seoul

# 프로필·DB·키 같은 설정은 이미지에 넣지 않고 실행할 때 환경변수로 주입한다
# 예) SPRING_PROFILES_ACTIVE=dev
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

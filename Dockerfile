# ============================================================
# Multi-stage Dockerfile — Spring Boot backend
# ============================================================

# Stage 1: Build
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src

# Install Maven and build (skip tests for faster image build)
RUN apk add --no-cache maven && \
    mvn package -DskipTests

# Stage 2: Runtime (much smaller image)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

# Render free tier: 512 MB RAM
# -XX:MaxRAMPercentage=75 → use up to 75% of available RAM for heap
# -XX:+UseSerialGC → lighter GC for small containers
# -Djava.security.egd → faster SecureRandom (faster startup)
EXPOSE 8080
ENTRYPOINT ["java", \
  "-XX:MaxRAMPercentage=75.0", \
  "-XX:+UseSerialGC", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]


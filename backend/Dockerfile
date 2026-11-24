# Stage 1: Build the Application
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Copy Gradle wrapper and configuration
COPY gradlew gradlew.bat ./
COPY gradle gradle
COPY build.gradle.kts settings.gradle.kts ./

# Download dependencies (caching layer)
RUN chmod +x ./gradlew && ./gradlew dependencies --no-daemon || true

# Copy source code and build production bootJar
COPY src src
RUN ./gradlew bootJar -x test --no-daemon

# Stage 2: Minimal Production JRE Runtime
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Create a secure non-root user
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copy executable jar from builder
COPY --from=builder /app/build/libs/lifelink-backend-1.0.0-SNAPSHOT.jar app.jar

RUN chown -R appuser:appgroup /app
USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

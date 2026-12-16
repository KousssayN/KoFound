# KoFound — multi-stage Docker build
# Build stage: Maven + JDK 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Cache dependencies first (only re-downloaded when pom.xml changes)
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline -DskipTests

# Compile and package (tests need a database, so they are not run during the
# image build — run them against a real DB with `docker compose up` + curl,
# or locally with a PostgreSQL instance available)
COPY src src
RUN ./mvnw -B package -DskipTests

# Runtime stage: slim JRE, non-root user
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S kofound && adduser -S kofound -G kofound \
    && mkdir -p /app/uploads && chown -R kofound:kofound /app
USER kofound

COPY --from=build /build/target/*.jar app.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

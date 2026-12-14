# Build stage
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd -r stagecraft && useradd -r -g stagecraft stagecraft
COPY --from=build /workspace/target/stagecraft-intelligence-*.jar app.jar
RUN mkdir -p /app/storage && chown -R stagecraft:stagecraft /app
USER stagecraft
EXPOSE 8080
ENV SERVER_PORT=8080 STORAGE_ROOT=/app/storage
HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]

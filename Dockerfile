FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app
COPY PingPongServer.java .
RUN javac PingPongServer.java

# Multi-stage build with security hardening
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Create non-root user for security (critical! runs as root otherwise)
RUN groupadd -r appuser && useradd -r -g appuser \
    --no-create-home \
    --home-dir /app \
    --shell /sbin/nologin \
    appuser

COPY --from=build /app/PingPongServer.class .
USER appuser

EXPOSE 8080
ENV PORT=8080
ENV HEALTH_PATH=health

CMD ["java", "-Xmx128m", "-Xms64m", "PingPongServer"]

# Health check for orchestrators (Kubernetes, Docker Swarm)
HEALTHCHECK --interval=30s --timeout=3s --retries=3 \
  CMD curl -f http://localhost:8080/health || exit 1
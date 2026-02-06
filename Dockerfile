FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app
COPY PingPongServer.java .
RUN javac PingPongServer.java

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /app/PingPongServer.class .
EXPOSE 8080
CMD ["java", "PingPongServer"]

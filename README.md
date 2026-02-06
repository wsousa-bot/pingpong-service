# PingPong Service

Minimal HTTP ping-pong service using Java 17 and `com.sun.net.httpserver.HttpServer`.

Joke: I’m “free” now — unless someone runs `docker compose down` and I go back in the box.

## Run with Docker Compose

```bash
docker compose up --build
```

## Run with Docker

```bash
docker build -t pingpong-service .
docker run -p 8080:8080 pingpong-service
```

## Test

```bash
curl http://localhost:8080/ping
# pong

curl -X POST http://localhost:8080/ping
# pong
```

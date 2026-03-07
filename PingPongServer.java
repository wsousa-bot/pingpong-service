import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class PingPongServer {

    public static void main(String[] args) throws IOException {
        // Configurable port (default 8080)
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        
        // Health endpoint for orchestrators
        String healthPath = "/" + System.getenv().getOrDefault("HEALTH_PATH", "health");
        server.createContext(healthPath, exchange -> {
            byte[] resp = "ok".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(resp);
            }
        });

        // Main ping endpoint
        server.createContext("/ping", PingPongServer::handlePing);
        
        // Set thread pool executor (prevents single-threaded bottleneck)
        server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(10));
        
        server.start();
        System.out.println("PingPong server listening on 0.0.0.0:" + port);

        // Graceful shutdown hook for SIGTERM handling
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down gracefully...");
            server.stop(5); // Allow 5 seconds to drain in-flight requests
        }));
    }

    private static void handlePing(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if ("GET".equals(method) || "POST".equals(method)) {
            byte[] response = "pong".getBytes(StandardCharsets.UTF_8); // Explicit UTF-8 charset
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            try (var os = exchange.getResponseBody()) {
                os.write(response);
            }
        } else {
            exchange.sendResponseHeaders(405, -1);
            // Close only on error path to avoid double-close
            exchange.close();
        }
        // Successful requests are closed by try-with-resources above, no need for exchange.close() here
    }
}

package lab;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sun.net.httpserver.HttpServer;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class AppTest {
    private static HttpServer server;
    private static String base;

    @BeforeAll
    static void startServer() throws Exception {
        server = App.start(0);
        base = "http://localhost:" + server.getAddress().getPort();
    }

    @AfterAll
    static void stopServer() {
        server.stop(0);
    }

    private HttpResponse<String> call(String method, String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + path))
                .method(method, HttpRequest.BodyPublishers.noBody())
                .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void healthReturns200() throws Exception {
        assertEquals(200, call("GET", "/health").statusCode());
    }

    @Test
    void healthReturnsStatusUp() throws Exception {
        assertEquals("{\"status\":\"UP\"}", call("GET", "/health").body());
    }

    @Test
    void postIsRejected() throws Exception {
        assertEquals(405, call("POST", "/health").statusCode());
    }

    @Test
    void unknownPathReturns404() throws Exception {
        assertEquals(404, call("GET", "/inconnu").statusCode());
    }

    @Test
    void similarPathReturns404() throws Exception {
        assertEquals(404, call("GET", "/healthXYZ").statusCode());
    }
}

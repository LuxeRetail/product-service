package com.luxeretail.shared.infrastructure.client;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.*;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class HttpEmployeeDirectoryTest {
    HttpServer server;
    String base, body, authorization;
    int status;
    @BeforeEach void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            authorization = exchange.getRequestHeaders().getFirst("Authorization");
            var bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start(); base = "http://127.0.0.1:" + server.getAddress().getPort();
    }
    @AfterEach void stop() { server.stop(0); }
    @Test void activeEmployeeUsesServiceToken() {
        status = 200; body = "{\"employeeId\":\"emp-1\",\"employmentStatus\":\"ACTIVE\"}";
        new HttpEmployeeDirectory(base, "service-token").requireActive("emp-1");
        assertEquals("Bearer service-token", authorization);
    }
    @Test void rejectsMissingInactiveAndMalformedEmployees() {
        status = 404; body = "{}"; assertStatus(404);
        status = 200; body = "{\"employeeId\":\"emp-1\",\"employmentStatus\":\"INACTIVE\"}"; assertStatus(409);
        body = "{\"employeeId\":\"another\",\"employmentStatus\":\"ACTIVE\"}"; assertStatus(502);
        body = "{}"; assertStatus(502);
    }
    @Test void outageAndAuthenticationFailuresFailClosed() {
        body = "{}";
        for (int code : new int[] {401, 403, 429, 500, 503}) { status = code; assertStatus(503); }
        assertEquals(503, assertThrows(ResponseStatusException.class,
                () -> new HttpEmployeeDirectory(base, "").requireActive("emp-1")).getStatusCode().value());
    }
    private void assertStatus(int expected) {
        assertEquals(expected, assertThrows(ResponseStatusException.class,
                () -> new HttpEmployeeDirectory(base, "token").requireActive("emp-1")).getStatusCode().value());
    }
}

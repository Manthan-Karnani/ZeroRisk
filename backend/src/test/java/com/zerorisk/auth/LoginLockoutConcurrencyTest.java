package com.zerorisk.auth;

import com.zerorisk.auth.lockout.LoginAttemptRepository;
import com.zerorisk.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Many wrong passwords fired at the same instant over real HTTP. The lock-out must
 * still allow exactly 2 "wrong password" answers before locking, never more, and
 * nothing may fail with a 500.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LoginLockoutConcurrencyTest {

    private static final int PARALLEL_REQUESTS = 10;

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository users;

    @Autowired
    private LoginAttemptRepository loginAttempts;

    private final HttpClient http = HttpClient.newHttpClient();

    @BeforeEach
    void setUp() {
        users.deleteAll();
        loginAttempts.deleteAll();
    }

    private HttpResponse<String> post(String path, String username, String password) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }

    /** Sends all requests at once (they wait on a latch) and counts the status codes. */
    private Map<Integer, Long> fireAtOnce(String username) throws Exception {
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(PARALLEL_REQUESTS)) {
            for (int i = 0; i < PARALLEL_REQUESTS; i++) {
                Callable<Integer> call = () -> {
                    go.await();
                    return post("/api/auth/login", username, "wrongpass").statusCode();
                };
                results.add(pool.submit(call));
            }
            go.countDown();
            List<Integer> codes = new ArrayList<>();
            for (Future<Integer> f : results) codes.add(f.get());
            return codes.stream().collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        }
    }

    @Test
    void simultaneousWrongPasswordsOnARealAccount() throws Exception {
        assertThat(post("/api/auth/register", "Kabir", "secret123").statusCode()).isEqualTo(201);

        Map<Integer, Long> codes = fireAtOnce("Kabir");

        assertThat(codes).containsOnlyKeys(401, 429);
        assertThat(codes.get(401)).isEqualTo(2L);
        assertThat(codes.get(429)).isEqualTo(PARALLEL_REQUESTS - 2L);

        // And the correct password is now refused.
        assertThat(post("/api/auth/login", "Kabir", "secret123").statusCode()).isEqualTo(429);
    }

    @Test
    void simultaneousMistakesWhenTheRowAlreadyExists() throws Exception {
        // One earlier mistake, so the row exists and the requests queue on its row lock.
        assertThat(post("/api/auth/register", "Leela", "secret123").statusCode()).isEqualTo(201);
        assertThat(post("/api/auth/login", "Leela", "wrongpass").statusCode()).isEqualTo(401);

        Map<Integer, Long> codes = fireAtOnce("Leela");

        assertThat(codes).containsOnlyKeys(401, 429);
        assertThat(codes.get(401)).isEqualTo(1L);
    }

    @Test
    void simultaneousFirstMistakesOnANewName() throws Exception {
        // No row exists yet, so every request tries to create it at the same moment.
        Map<Integer, Long> codes = fireAtOnce("BrandNewName");

        assertThat(codes).containsOnlyKeys(401, 429);
        assertThat(codes.get(401)).isEqualTo(2L);
        assertThat(loginAttempts.findAll()).hasSize(1);
    }
}

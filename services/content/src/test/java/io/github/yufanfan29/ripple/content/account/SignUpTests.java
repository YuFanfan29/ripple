package io.github.yufanfan29.ripple.content.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import io.github.yufanfan29.ripple.content.ContentServiceTest;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestClient;

/**
 * Signs up through HTTP, the way a client does. The tests share one database, so each test uses its
 * own usernames.
 */
@ContentServiceTest
class SignUpTests {

  private static final String PASSWORD = "correct horse battery";

  private final RestClient client;
  private final AccountMapper accounts;
  private final PasswordEncoder passwordEncoder;

  SignUpTests(
      @Value("${local.server.port}") int port,
      AccountMapper accounts,
      PasswordEncoder passwordEncoder) {
    this.client = RestClient.create("http://localhost:" + port);
    this.accounts = accounts;
    this.passwordEncoder = passwordEncoder;
  }

  @Test
  void signUpCreatesAnAccount() {
    Instant before = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    Response response = signUp(Map.of("username", "sign_up_alice", "password", PASSWORD));

    assertThat(response.status()).isEqualTo(201);
    assertThat(response.contentType()).isEqualTo(MediaType.APPLICATION_JSON);
    assertThat(response.<Map<String, Object>>json("$"))
        .containsOnlyKeys("id", "username", "createdAt");
    assertThat(response.<String>json("$.username")).isEqualTo("sign_up_alice");
    Instant createdAt = Instant.parse(response.json("$.createdAt"));
    assertThat(createdAt).isBetween(before, Instant.now());

    Account stored = accounts.findByUsername("sign_up_alice").orElseThrow();
    assertThat(response.<String>json("$.id")).isEqualTo(Long.toString(stored.id()));
    assertThat(stored.passwordHash()).startsWith("{bcrypt}");
    assertThat(passwordEncoder.matches(PASSWORD, stored.passwordHash())).isTrue();
  }

  @Test
  void takenUsernameIsAConflict() {
    Response first = signUp(Map.of("username", "sign_up_bob", "password", PASSWORD));

    Response second = signUp(Map.of("username", "sign_up_bob", "password", "another password"));

    assertThat(second.status()).isEqualTo(409);
    assertThat(second.contentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
    Account stored = accounts.findByUsername("sign_up_bob").orElseThrow();
    assertThat(first.<String>json("$.id")).isEqualTo(Long.toString(stored.id()));
  }

  @Test
  void concurrentSignUpsWithOneUsernameCreateOneAccount() throws Exception {
    int clients = 10;
    CountDownLatch start = new CountDownLatch(1);
    Callable<Integer> attempt =
        () -> {
          start.await();
          return signUp(Map.of("username", "sign_up_carol", "password", PASSWORD)).status();
        };

    List<Integer> statuses = new ArrayList<>();
    ExecutorService executor = Executors.newFixedThreadPool(clients);
    try {
      List<Future<Integer>> results = new ArrayList<>();
      for (int i = 0; i < clients; i++) {
        results.add(executor.submit(attempt));
      }
      start.countDown();
      for (Future<Integer> result : results) {
        statuses.add(result.get());
      }
    } finally {
      executor.shutdownNow();
    }

    assertThat(statuses).containsOnly(201, 409).containsOnlyOnce(201);
  }

  @ParameterizedTest
  @ValueSource(strings = {"ab", "abcdefghijklmnopqrstu", "Alice", "al ice", "al-ice", "名前です"})
  void invalidUsernamesAreRejected(String username) {
    Response response = signUp(Map.of("username", username, "password", PASSWORD));

    assertThat(response.status()).isEqualTo(400);
    assertThat(response.<List<String>>json("$.errors[*].field")).containsExactly("username");
  }

  static Stream<String> invalidPasswords() {
    return Stream.of(
        "seven77", // 7 bytes
        "a".repeat(73), // 73 bytes
        "密".repeat(25)); // only 25 characters, but 75 bytes in UTF-8
  }

  @ParameterizedTest
  @MethodSource("invalidPasswords")
  void invalidPasswordsAreRejected(String password) {
    Response response = signUp(Map.of("username", "sign_up_dave", "password", password));

    assertThat(response.status()).isEqualTo(400);
    assertThat(response.<List<String>>json("$.errors[*].field")).containsExactly("password");
  }

  @Test
  void passwordsAtTheLimitsAreAccepted() {
    assertThat(signUp(Map.of("username", "sign_up_min", "password", "eight888")).status())
        .isEqualTo(201);
    assertThat(signUp(Map.of("username", "sign_up_max", "password", "a".repeat(72))).status())
        .isEqualTo(201);
    assertThat(signUp(Map.of("username", "sign_up_cjk", "password", "密".repeat(24))).status())
        .isEqualTo(201);
  }

  @Test
  void missingFieldsAreRejected() {
    Response response = signUp(Map.of());

    assertThat(response.status()).isEqualTo(400);
    assertThat(response.<List<String>>json("$.errors[*].field"))
        .containsExactlyInAnyOrder("username", "password");
  }

  private Response signUp(Map<String, String> body) {
    return client
        .post()
        .uri("/v1/accounts")
        .contentType(MediaType.APPLICATION_JSON)
        .body(body)
        .exchange(
            (request, response) ->
                new Response(
                    response.getStatusCode().value(),
                    response.getHeaders().getContentType(),
                    new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8)));
  }

  /** An HTTP response, read in full, so tests can check any status without exceptions. */
  private record Response(int status, MediaType contentType, String body) {

    <T> T json(String path) {
      return JsonPath.read(body, path);
    }
  }
}

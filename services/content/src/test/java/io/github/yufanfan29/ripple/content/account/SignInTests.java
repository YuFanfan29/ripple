package io.github.yufanfan29.ripple.content.account;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.yufanfan29.ripple.content.ApiClient;
import io.github.yufanfan29.ripple.content.ApiClient.ApiResponse;
import io.github.yufanfan29.ripple.content.ContentServiceTest;
import io.github.yufanfan29.ripple.content.TestTokenKeys;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * Signs in through HTTP, the way a client does, and reads the token with the public key, the way
 * another service will. The tests share one database, so each test uses its own usernames.
 */
@ContentServiceTest
class SignInTests {

  private static final String PASSWORD = "correct horse battery";

  private final ApiClient api;
  private final JwtDecoder publicKeyDecoder =
      NimbusJwtDecoder.withPublicKey(TestTokenKeys.publicKey()).build();

  SignInTests(@Value("${local.server.port}") int port) {
    this.api = new ApiClient(port);
  }

  @Test
  void signInReturnsAnAccessToken() {
    String accountId = signUp("sign_in_alice");
    Instant before = Instant.now().truncatedTo(ChronoUnit.SECONDS);

    ApiResponse response = signIn("sign_in_alice", PASSWORD);

    assertThat(response.status()).isEqualTo(200);
    assertThat(response.<String>json("$.tokenType")).isEqualTo("Bearer");
    // decode checks the signature with the public key, and the expiry.
    Jwt token = publicKeyDecoder.decode(response.json("$.accessToken"));
    assertThat(token.getHeaders()).containsEntry("alg", "RS256");
    assertThat(token.getSubject()).isEqualTo(accountId);
    assertThat(token.getClaimAsString(JwtClaimNames.ISS)).isEqualTo("ripple-content");
    assertThat(token.getIssuedAt()).isBetween(before, Instant.now());
    assertThat(token.getExpiresAt()).isEqualTo(token.getIssuedAt().plus(Duration.ofHours(1)));
    assertThat(Instant.parse(response.json("$.expiresAt"))).isEqualTo(token.getExpiresAt());
  }

  @Test
  void tokensAreNeverCached() {
    signUp("sign_in_cache");

    ApiResponse response = signIn("sign_in_cache", PASSWORD);

    assertThat(response.headers().getCacheControl()).isEqualTo("no-store");
  }

  @Test
  void wrongPasswordIsUnauthorized() {
    signUp("sign_in_bob");

    ApiResponse response = signIn("sign_in_bob", "not the password");

    assertThat(response.status()).isEqualTo(401);
    assertThat(response.contentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
    assertThat(response.<String>json("$.detail")).isEqualTo("The username or password is wrong.");
  }

  @Test
  void unknownUsernameGetsTheSameAnswerAsAWrongPassword() {
    signUp("sign_in_carol");

    ApiResponse wrongPassword = signIn("sign_in_carol", "not the password");
    ApiResponse unknownUsername = signIn("sign_in_nobody", PASSWORD);

    assertThat(unknownUsername.status()).isEqualTo(wrongPassword.status());
    assertThat(unknownUsername.body()).isEqualTo(wrongPassword.body());
  }

  @Test
  void missingFieldsAreRejected() {
    ApiResponse response = api.post("/v1/tokens", Map.of());

    assertThat(response.status()).isEqualTo(400);
    assertThat(response.<List<String>>json("$.errors[*].field"))
        .containsExactlyInAnyOrder("username", "password");
  }

  /** Signs up and returns the new account's ID. */
  private String signUp(String username) {
    ApiResponse response =
        api.post("/v1/accounts", Map.of("username", username, "password", PASSWORD));
    assertThat(response.status()).isEqualTo(201);
    return response.json("$.id");
  }

  private ApiResponse signIn(String username, String password) {
    return api.post("/v1/tokens", Map.of("username", username, "password", password));
  }
}

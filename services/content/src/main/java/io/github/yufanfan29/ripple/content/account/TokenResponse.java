package io.github.yufanfan29.ripple.content.account;

import io.github.yufanfan29.ripple.content.account.TokenService.AccessToken;
import java.time.Instant;

/**
 * A new access token, as the API shows it. Clients send it back as {@code Authorization: Bearer
 * <accessToken>}.
 */
record TokenResponse(String accessToken, String tokenType, Instant expiresAt) {

  static TokenResponse of(AccessToken token) {
    return new TokenResponse(token.value(), "Bearer", token.expiresAt());
  }

  /** Leaves out the token itself, so that it never ends up in a log by accident. */
  @Override
  public String toString() {
    return "TokenResponse[tokenType=" + tokenType + ", expiresAt=" + expiresAt + "]";
  }
}

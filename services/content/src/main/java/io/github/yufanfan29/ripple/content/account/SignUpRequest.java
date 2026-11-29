package io.github.yufanfan29.ripple.content.account;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * The body of {@code POST /v1/accounts}.
 *
 * @param username 3 to 20 lowercase letters, digits, or underscores
 * @param password 8 to 72 bytes in UTF-8. bcrypt uses only the first 72 bytes of a password, so a
 *     longer one would not be checked in full.
 */
record SignUpRequest(
    @NotNull
        @Pattern(
            regexp = "[a-z0-9_]{3,20}",
            message = "must be 3 to 20 lowercase letters, digits, or underscores")
        String username,
    @NotNull @Utf8Length(min = 8, max = 72) String password) {

  /** Leaves out the password, so that it never ends up in a log by accident. */
  @Override
  public String toString() {
    return "SignUpRequest[username=" + username + "]";
  }
}

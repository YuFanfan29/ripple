package io.github.yufanfan29.ripple.content.account;

import jakarta.validation.constraints.NotNull;

/**
 * The body of {@code POST /v1/tokens}. There are no format rules: a username or password that
 * breaks the sign-up rules simply does not match any account.
 */
record SignInRequest(@NotNull String username, @NotNull String password) {

  /** Leaves out the password, so that it never ends up in a log by accident. */
  @Override
  public String toString() {
    return "SignInRequest[username=" + username + "]";
  }
}

package io.github.yufanfan29.ripple.content.account;

import java.time.Instant;

/**
 * An account as the API shows it. The ID is a string, because JavaScript cannot represent every
 * 64-bit integer exactly (see docs/conventions.md). The password hash never leaves the service.
 */
record AccountResponse(String id, String username, Instant createdAt) {

  static AccountResponse of(Account account) {
    return new AccountResponse(
        Long.toString(account.id()), account.username(), account.createdAt());
  }
}

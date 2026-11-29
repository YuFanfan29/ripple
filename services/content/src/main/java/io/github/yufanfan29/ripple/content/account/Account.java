package io.github.yufanfan29.ripple.content.account;

import java.time.Instant;

/** One row of the {@code accounts} table. */
record Account(
    long id, String username, String passwordHash, Instant createdAt, Instant updatedAt) {

  /** Leaves out the password hash, so that it never ends up in a log by accident. */
  @Override
  public String toString() {
    return "Account[id=" + id + ", username=" + username + ", createdAt=" + createdAt + "]";
  }
}

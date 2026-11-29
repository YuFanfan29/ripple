-- Accounts that people sign up with. The unique index makes sure that two
-- accounts never share a username, even when two sign-ups arrive at once.
CREATE TABLE accounts (
  id            BIGINT UNSIGNED NOT NULL,
  username      VARCHAR(20)     NOT NULL,
  -- The algorithm's name comes first, such as {bcrypt}$2a$10$..., so that a
  -- later algorithm can live next to old hashes. 255 leaves room for that.
  password_hash VARCHAR(255)    NOT NULL,
  created_at    DATETIME(6)     NOT NULL,
  updated_at    DATETIME(6)     NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_accounts_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

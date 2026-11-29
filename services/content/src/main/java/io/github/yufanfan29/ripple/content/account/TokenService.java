package io.github.yufanfan29.ripple.content.account;

import io.github.yufanfan29.ripple.content.token.TokenProperties;
import java.time.Instant;
import java.time.InstantSource;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Signs people in and gives them access tokens (see ADR 0005). */
@Service
class TokenService {

  private final AccountMapper accounts;
  private final PasswordChecker passwordChecker;
  private final JwtEncoder jwtEncoder;
  private final TokenProperties properties;
  private final InstantSource clock;

  TokenService(
      AccountMapper accounts,
      PasswordEncoder passwordEncoder,
      JwtEncoder jwtEncoder,
      TokenProperties properties,
      InstantSource clock) {
    this.accounts = accounts;
    this.passwordChecker = new PasswordChecker(passwordEncoder);
    this.jwtEncoder = jwtEncoder;
    this.properties = properties;
    this.clock = clock;
  }

  /**
   * Checks the username and password, and returns a new access token.
   *
   * @throws WrongCredentialsException if there is no such account or the password is wrong
   */
  AccessToken signIn(String username, String password) {
    Optional<Account> account = accounts.findByUsername(username);
    if (!passwordChecker.matches(account, password)) {
      throw new WrongCredentialsException();
    }
    // JWT times are whole seconds, so expiresAt in the response matches the exp claim exactly.
    Instant issuedAt = clock.instant().truncatedTo(ChronoUnit.SECONDS);
    Instant expiresAt = issuedAt.plus(properties.lifetime());
    JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .issuer(properties.issuer())
            .subject(Long.toString(account.orElseThrow().id()))
            .issuedAt(issuedAt)
            .expiresAt(expiresAt)
            .build();
    JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
    String value = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    return new AccessToken(value, expiresAt);
  }

  /** A signed access token and the moment it stops working. */
  record AccessToken(String value, Instant expiresAt) {

    /** Leaves out the token itself, so that it never ends up in a log by accident. */
    @Override
    public String toString() {
      return "AccessToken[expiresAt=" + expiresAt + "]";
    }
  }
}

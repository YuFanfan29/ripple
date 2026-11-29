package io.github.yufanfan29.ripple.content.token;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings for access tokens (see ADR 0005).
 *
 * <p>The key paths are strings, not {@link java.nio.file.Path}s. Spring would turn a string into a
 * {@code Path} through its resource loading, which in the web server reads a relative path such as
 * {@code ../../.data/jwt/private.pem} as a web resource, and Tomcat rejects any path that climbs
 * above the root.
 *
 * @param issuer the {@code iss} claim of every token, which names who issued it
 * @param lifetime how long a token works after it is issued
 * @param privateKeyPath a PEM file (PKCS #8) with the RSA private key that signs tokens
 * @param publicKeyPath a PEM file (X.509) with the public key of the same pair, which checks them
 */
@ConfigurationProperties("content.tokens")
public record TokenProperties(
    String issuer, Duration lifetime, String privateKeyPath, String publicKeyPath) {}

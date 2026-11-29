package io.github.yufanfan29.ripple.content.token;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * Loads the RS256 key pair for access tokens (see ADR 0005). The service refuses to start if a key
 * file is missing or the two keys do not belong together, because every token it signed would be
 * useless.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(TokenProperties.class)
class TokenConfiguration {

  @Bean
  JwtEncoder jwtEncoder(TokenProperties properties) {
    Path privateKeyPath = Path.of(properties.privateKeyPath());
    Path publicKeyPath = Path.of(properties.publicKeyPath());
    RSAPrivateKey privateKey = read(privateKeyPath, RsaKeyConverters.pkcs8());
    RSAPublicKey publicKey = read(publicKeyPath, RsaKeyConverters.x509());
    // The two keys of an RSA pair share the same modulus.
    if (!privateKey.getModulus().equals(publicKey.getModulus())) {
      throw new IllegalStateException(
          "The token keys do not belong together: "
              + publicKeyPath
              + " is not the public key of "
              + privateKeyPath);
    }
    return NimbusJwtEncoder.withKeyPair(publicKey, privateKey)
        .algorithm(SignatureAlgorithm.RS256)
        .build();
  }

  private static <T> T read(Path path, Converter<InputStream, T> converter) {
    try (InputStream pem = Files.newInputStream(path)) {
      return converter.convert(pem);
    } catch (NoSuchFileException e) {
      throw new IllegalStateException(
          "There is no token key at "
              + path.toAbsolutePath()
              + ". For local development, run `make keys` in the repository root.",
          e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the token key at " + path, e);
    }
  }
}

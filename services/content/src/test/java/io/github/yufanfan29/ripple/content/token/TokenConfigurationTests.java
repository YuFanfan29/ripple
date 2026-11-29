package io.github.yufanfan29.ripple.content.token;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.yufanfan29.ripple.content.TestTokenKeys;
import io.github.yufanfan29.ripple.content.TestTokenKeys.KeyFiles;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/** Checks how the service loads its token keys. It needs no MySQL. */
class TokenConfigurationTests {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withUserConfiguration(TokenConfiguration.class)
          .withPropertyValues("content.tokens.issuer=ripple-content", "content.tokens.lifetime=1h");

  @Test
  void signsTokensThatThePublicKeyVerifies() {
    contextRunner
        .withPropertyValues(keyPaths(TestTokenKeys.files()))
        .run(
            context -> {
              JwtEncoder encoder = context.getBean(JwtEncoder.class);
              JwtEncoderParameters parameters =
                  JwtEncoderParameters.from(
                      JwsHeader.with(SignatureAlgorithm.RS256).build(),
                      JwtClaimsSet.builder().subject("42").build());

              String token = encoder.encode(parameters).getTokenValue();

              NimbusJwtDecoder decoder =
                  NimbusJwtDecoder.withPublicKey(TestTokenKeys.publicKey()).build();
              assertThat(decoder.decode(token).getSubject()).isEqualTo("42");
            });
  }

  @Test
  void refusesToStartWhenTheKeysDoNotBelongTogether() {
    KeyFiles one = TestTokenKeys.write(TestTokenKeys.newPair());
    KeyFiles other = TestTokenKeys.write(TestTokenKeys.newPair());

    contextRunner
        .withPropertyValues(
            "content.tokens.private-key-path=" + one.privateKey(),
            "content.tokens.public-key-path=" + other.publicKey())
        .run(
            context ->
                assertThat(context)
                    .hasFailed()
                    .getFailure()
                    .hasStackTraceContaining("do not belong together"));
  }

  @Test
  void refusesToStartWithoutKeyFilesAndSaysHowToCreateThem() {
    contextRunner
        .withPropertyValues(
            "content.tokens.private-key-path=/no/such/private.pem",
            "content.tokens.public-key-path=/no/such/public.pem")
        .run(
            context ->
                assertThat(context).hasFailed().getFailure().hasStackTraceContaining("make keys"));
  }

  private static String[] keyPaths(KeyFiles files) {
    return new String[] {
      "content.tokens.private-key-path=" + files.privateKey(),
      "content.tokens.public-key-path=" + files.publicKey()
    };
  }
}

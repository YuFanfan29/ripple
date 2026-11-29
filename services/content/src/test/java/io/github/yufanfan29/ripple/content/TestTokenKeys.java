package io.github.yufanfan29.ripple.content;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

/**
 * RS256 key pairs for tests. Every test run creates its own pair and writes it to temporary PEM
 * files, in the same format as {@code make keys}, so no private key is ever committed.
 */
public final class TestTokenKeys {

  private static final KeyPair PAIR = newPair();
  private static final KeyFiles FILES = write(PAIR);

  private TestTokenKeys() {}

  /** The public key of the pair that the content service uses during tests. */
  public static RSAPublicKey publicKey() {
    return (RSAPublicKey) PAIR.getPublic();
  }

  /** The PEM files of the pair that the content service uses during tests. */
  public static KeyFiles files() {
    return FILES;
  }

  public static KeyPair newPair() {
    try {
      KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
      generator.initialize(2048);
      return generator.generateKeyPair();
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }

  /** Writes a key pair to new temporary PEM files, which are deleted when the JVM exits. */
  public static KeyFiles write(KeyPair pair) {
    try {
      Path directory = Files.createTempDirectory("ripple-test-keys");
      directory.toFile().deleteOnExit();
      Path privateKey = directory.resolve("private.pem");
      Path publicKey = directory.resolve("public.pem");
      Files.writeString(privateKey, pem("PRIVATE KEY", pair.getPrivate().getEncoded()));
      Files.writeString(publicKey, pem("PUBLIC KEY", pair.getPublic().getEncoded()));
      privateKey.toFile().deleteOnExit();
      publicKey.toFile().deleteOnExit();
      return new KeyFiles(privateKey, publicKey);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static String pem(String type, byte[] der) {
    Base64.Encoder encoder = Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.US_ASCII));
    return "-----BEGIN "
        + type
        + "-----\n"
        + encoder.encodeToString(der)
        + "\n-----END "
        + type
        + "-----\n";
  }

  /** A private key file and the file of its public key. */
  public record KeyFiles(Path privateKey, Path publicKey) {}
}

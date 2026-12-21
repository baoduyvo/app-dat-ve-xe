package doan.cuoiky.nhom1.services.auth;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static org.assertj.core.api.Assertions.assertThat;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sun.net.httpserver.HttpServer;
import doan.cuoiky.nhom1.configs.AppleConfig;
import doan.cuoiky.nhom1.configs.properties.AppleProperties;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Token ký thật bằng RSA; máy chủ khóa công khai của Apple được thay bằng máy chủ nội bộ. */
class AppleAuthServiceTest {
  private static final String APP = "com.vexeviet.app";
  // SHA-256 của "abc"
  private static final String ABC_HASH =
      "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";

  private static RSAKey appleKey;
  private static HttpServer server;

  private final AppleProperties properties = new AppleProperties();
  private AppleAuthService service;
  private JWTClaimsSet.Builder claims;

  @BeforeAll
  static void startServer() throws Exception {
    appleKey = new RSAKeyGenerator(2048).keyID("k1").generate();
    byte[] keys = new JWKSet(appleKey.toPublicJWK()).toString().getBytes(StandardCharsets.UTF_8);
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.createContext(
        "/keys",
        exchange -> {
          exchange.getResponseHeaders().add("Content-Type", "application/json");
          exchange.sendResponseHeaders(200, keys.length);
          exchange.getResponseBody().write(keys);
          exchange.close();
        });
    server.start();
  }

  @AfterAll
  static void stopServer() {
    server.stop(0);
  }

  @BeforeEach
  void setUp() {
    properties.setClientIds(List.of(APP));
    useKeysFrom("/keys");
    claims =
        new JWTClaimsSet.Builder()
            .issuer("https://appleid.apple.com")
            .audience(APP)
            .subject("A1")
            .claim("email", "a@test.vn")
            .claim("email_verified", true)
            .expirationTime(Date.from(Instant.now().plusSeconds(600)));
  }

  @Test
  void readsUserFromToken() throws Exception {
    var info = service.verifyToken(sign(appleKey), null);
    assertThat(info.getProvider()).isEqualTo("APPLE");
    assertThat(info.getProviderUserId()).isEqualTo("A1");
    assertThat(info.getEmail()).isEqualTo("a@test.vn");
    assertThat(info.getName()).isNull();
  }

  @ParameterizedTest
  @CsvSource(
      value = {"true, a@test.vn", "false, null", "null, null"},
      nullValues = "null")
  void onlyVerifiedEmailIsUsed(String verified, String expected) throws Exception {
    claims.claim("email_verified", verified);
    assertThat(service.verifyToken(sign(appleKey), null).getEmail()).isEqualTo(expected);
  }

  @Test
  void rejectsTokenNotMeantForUs() throws Exception {
    claims.audience("com.other.app");
    assertRejected(sign(appleKey));
    claims.audience(APP).issuer("https://evil.test");
    assertRejected(sign(appleKey));
    claims.issuer("https://appleid.apple.com").subject(null);
    assertRejected(sign(appleKey));
  }

  @Test
  void rejectsExpiredToken() throws Exception {
    claims.expirationTime(Date.from(Instant.now().minusSeconds(600)));
    assertRejected(sign(appleKey));
    claims.expirationTime(null);
    assertRejected(sign(appleKey));
  }

  @Test
  void rejectsForgedToken() throws Exception {
    assertRejected(sign(new RSAKeyGenerator(2048).keyID("k1").generate()));
    assertRejected("khong-phai-token");
  }

  @ParameterizedTest
  @CsvSource(
      value = {
        "null, null, true",
        "null, abc, false",
        "abc, abc, true",
        ABC_HASH + ", abc, true",
        ABC_HASH + ", khac, false",
        ABC_HASH + ", null, false"
      },
      nullValues = "null")
  void nonceMustMatch(String inToken, String fromApp, boolean accepted) throws Exception {
    claims.claim("nonce", inToken);
    String token = sign(appleKey);
    if (accepted) {
      assertThat(service.verifyToken(token, fromApp).getProviderUserId()).isEqualTo("A1");
    } else {
      assertBusinessError(
          AuthErrorCode.AUTH_INVALID_TOKEN.get(), () -> service.verifyToken(token, fromApp));
    }
  }

  @Test
  void connectionErrorWhenKeysAreUnavailableOrNotConfigured() throws Exception {
    String token = sign(appleKey);
    useKeysFrom("/khong-co");
    assertBusinessError(
        AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR.get(), () -> service.verifyToken(token, null));
    useKeysFrom("/keys");
    properties.setClientIds(List.of());
    assertBusinessError(
        AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR.get(), () -> service.verifyToken(token, null));
  }

  private void assertRejected(String token) {
    assertBusinessError(
        AuthErrorCode.AUTH_INVALID_TOKEN.get(), () -> service.verifyToken(token, null));
  }

  private void useKeysFrom(String path) {
    properties.setJwkSetUri("http://localhost:" + server.getAddress().getPort() + path);
    service = new AppleAuthService(properties, new AppleConfig(properties).appleJwtDecoder());
  }

  private String sign(RSAKey key) throws Exception {
    SignedJWT jwt =
        new SignedJWT(
            new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(key.getKeyID()).build(),
            claims.build());
    jwt.sign(new RSASSASigner(key));
    return jwt.serialize();
  }
}

package doan.cuoiky.nhom1.services.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import doan.cuoiky.nhom1.configs.properties.GoogleProperties;
import doan.cuoiky.nhom1.dtos.reponse.auth.GoogleTokenResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.user.SocialUserResponseDTO;
import doan.cuoiky.nhom1.shared.enums.auth.SocialProvider;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.io.IOException;
import java.time.Instant;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class GoogleAuthService {
  final GoogleProperties googleProperties;
  private final OkHttpClient okHttpClient;

  private static final String TOKEN_URL = "https://oauth2.googleapis.com/token";

  public SocialUserResponseDTO verifyToken(String token) {
    try {
      GoogleIdTokenVerifier verifier =
          new GoogleIdTokenVerifier.Builder(
                  GoogleNetHttpTransport.newTrustedTransport(), GsonFactory.getDefaultInstance())
              .setAudience(Collections.singletonList(googleProperties.getClientId()))
              .build();

      GoogleIdToken googleIdToken = verifier.verify(token);
      if (googleIdToken == null) {
        throw new RuntimeException("Invalid Google token");
      }

      GoogleIdToken.Payload payload = googleIdToken.getPayload();

      // Check email verified
      Boolean emailVerified = payload.getEmailVerified();
      if (emailVerified == null || !emailVerified) {
        throw new IllegalArgumentException("Email not verified");
      }

      return SocialUserResponseDTO.builder()
          .provider(SocialProvider.GOOGLE.name())
          .providerUserId(payload.getSubject())
          .email(payload.getEmail())
          .name((String) payload.get("name"))
          .avatarUrl((String) payload.get("picture"))
          .accessToken(null)
          .refreshToken(null)
          .expiresAt(null)
          .build();
    } catch (Exception e) {
      throw new RuntimeException("Failed to verify Google token", e);
    }
  }

  public SocialUserResponseDTO verifyAuthorizationCode(String authorizationCode) {
    try {
      log.debug("Exchanging Google authorization code");

      // Exchange code for tokens
      GoogleTokenResponseDTO tokenResponse = exchangeCodeForToken(authorizationCode);

      // Verify ID token and extract user info
      GoogleIdToken.Payload payload = verifyIdToken(tokenResponse.getIdToken());

      // Check email verified
      Boolean emailVerified = payload.getEmailVerified();
      if (emailVerified == null || !emailVerified) {
        log.warn("Email not verified - Email: {}", payload.getEmail());
        throw new BusinessException(AuthErrorCode.AUTH_PROVIDER_EMAIL_NOT_VERIFIED.get());
      }

      log.info("Google authorization code verified - UserId: {}", payload.getSubject());

      // Calculate expiry time
      Instant expiresAt = null;
      if (tokenResponse.getExpiresIn() != null) {
        expiresAt = Instant.now().plusSeconds(tokenResponse.getExpiresIn());
      }

      return SocialUserResponseDTO.builder()
          .provider(SocialProvider.GOOGLE.name())
          .providerUserId(payload.getSubject())
          .email(payload.getEmail())
          .name((String) payload.get("name"))
          .avatarUrl((String) payload.get("picture"))
          .accessToken(tokenResponse.getAccessToken())
          .refreshToken(tokenResponse.getRefreshToken())
          .expiresAt(expiresAt)
          .build();

    } catch (BusinessException e) {
      throw e;
    } catch (Exception e) {
      log.error("Failed to verify Google authorization code", e);
      throw new BusinessException(AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR.get());
    }
  }

  /** Exchange authorization code for tokens */
  private GoogleTokenResponseDTO exchangeCodeForToken(String code) throws IOException {
    RequestBody formBody =
        new FormBody.Builder()
            .add("code", code)
            .add("client_id", googleProperties.getClientId())
            .add("client_secret", googleProperties.getClientSecret())
            .add("redirect_uri", googleProperties.getRedirectUri())
            .add("grant_type", "authorization_code")
            .build();

    Request request = new Request.Builder().url(TOKEN_URL).post(formBody).build();

    try (Response response = okHttpClient.newCall(request).execute()) {
      if (response.body() == null) {
        log.error("Empty response body from Google");
        throw new BusinessException(AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR.get());
      }

      String responseBody = response.body().string();

      if (!response.isSuccessful()) {
        log.error(
            "Google token exchange failed - Status: {}, Body: {}", response.code(), responseBody);
        throw new BusinessException(AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR.get());
      }

      ObjectMapper mapper = new ObjectMapper();
      return mapper.readValue(responseBody, GoogleTokenResponseDTO.class);
    }
  }

  /** Verify ID Token from token response */
  private GoogleIdToken.Payload verifyIdToken(String idToken) throws Exception {
    GoogleIdTokenVerifier verifier =
        new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
            .setAudience(Collections.singletonList(googleProperties.getClientId()))
            .build();

    GoogleIdToken googleIdToken = verifier.verify(idToken);

    if (googleIdToken == null) {
      throw new BusinessException(AuthErrorCode.AUTH_INVALID_TOKEN.get());
    }

    return googleIdToken.getPayload();
  }
}

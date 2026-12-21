package doan.cuoiky.nhom1.services.auth.oauth;

import doan.cuoiky.nhom1.configs.properties.GoogleProperties;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.auth.LoginResponseDTO;
import doan.cuoiky.nhom1.facade.auth.AuthFacade;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GoogleOAuthHandler implements OAuthProviderHandler {

  private final GoogleProperties props;
  private final AuthFacade authFacade;

  @Override
  public String buildAuthorizationUrl(String state) {
    return String.format(
        "https://accounts.google.com/o/oauth2/v2/auth?"
            + "client_id=%s&redirect_uri=%s&response_type=code&scope=%s&state=%s",
        props.getClientId(),
        URLEncoder.encode(props.getRedirectUri(), StandardCharsets.UTF_8),
        URLEncoder.encode("email profile", StandardCharsets.UTF_8),
        state);
  }

  @Override
  public BaseResponse<LoginResponseDTO> login(String code) {

    return authFacade.loginWithGoogleOAuth2(code);
  }
}

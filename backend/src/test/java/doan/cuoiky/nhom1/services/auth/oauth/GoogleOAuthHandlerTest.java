package doan.cuoiky.nhom1.services.auth.oauth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import doan.cuoiky.nhom1.configs.properties.GoogleProperties;
import doan.cuoiky.nhom1.facade.auth.AuthFacade;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

class GoogleOAuthHandlerTest extends MockitoTestBase {
  @Mock AuthFacade authFacade;

  @Test
  void buildsUrlAndDelegatesLogin() {
    GoogleProperties properties = new GoogleProperties();
    properties.setClientId("client");
    properties.setRedirectUri("http://app.test/cb");
    GoogleOAuthHandler handler = new GoogleOAuthHandler(properties, authFacade);
    assertThat(handler.buildAuthorizationUrl("st"))
        .startsWith("https://accounts.google.com/")
        .contains("client_id=client", "http%3A%2F%2Fapp.test%2Fcb", "email+profile", "state=st");
    handler.login("code");
    verify(authFacade).loginWithGoogleOAuth2("code");
  }
}

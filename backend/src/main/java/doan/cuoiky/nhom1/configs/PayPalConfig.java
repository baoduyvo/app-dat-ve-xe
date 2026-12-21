package doan.cuoiky.nhom1.configs;

import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.OAuthTokenCredential;
import com.paypal.base.rest.PayPalRESTException;
import doan.cuoiky.nhom1.configs.properties.PayPalProperties;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class PayPalConfig {

  private final PayPalProperties payPalProperties;

  @Bean
  Map<String, String> paypalSdkConfig() {

    Map<String, String> configMap = new HashMap<>();
    configMap.put("mode", payPalProperties.getMode());
    return configMap;
  }

  @Bean
  OAuthTokenCredential oAuthTokenCredential() {

    return new OAuthTokenCredential(
        payPalProperties.getClientId(), payPalProperties.getClientSecret(), paypalSdkConfig());
  }

  @Bean
  APIContext apiContext() throws PayPalRESTException {

    APIContext context =
        new APIContext(
            payPalProperties.getClientId(),
            payPalProperties.getClientSecret(),
            payPalProperties.getMode());
    context.setConfigurationMap(paypalSdkConfig());
    return context;
  }
}

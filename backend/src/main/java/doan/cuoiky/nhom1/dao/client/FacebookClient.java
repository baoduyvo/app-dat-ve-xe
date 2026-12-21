package doan.cuoiky.nhom1.dao.client;

import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "facebookClient", url = "https://graph.facebook.com")
public interface FacebookClient {

  @PostMapping(
      value = "/v12.0/oauth/access_token",
      consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
  Map<String, Object> getAccessToken(@RequestParam Map<String, String> params);

  @GetMapping("/me")
  Map<String, Object> getUserInfo(
      @RequestParam("access_token") String accessToken, @RequestParam("fields") String fields);
}

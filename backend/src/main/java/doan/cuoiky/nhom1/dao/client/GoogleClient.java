package doan.cuoiky.nhom1.dao.client;

import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "googleClient", url = "https://oauth2.googleapis.com")
public interface GoogleClient {

  @GetMapping("/tokeninfo")
  Map<String, Object> verifyToken(@RequestParam("id_token") String idToken);

  @PostMapping(value = "/token", consumes = "application/x-www-form-urlencoded")
  Map<String, Object> getToken(@RequestParam Map<String, String> formData);
}

package doan.cuoiky.nhom1.services.auth.oauth;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.auth.LoginResponseDTO;

public interface OAuthProviderHandler {
  String buildAuthorizationUrl(String state);

  BaseResponse<LoginResponseDTO> login(String code);
}

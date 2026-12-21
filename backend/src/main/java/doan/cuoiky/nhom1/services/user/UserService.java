package doan.cuoiky.nhom1.services.user;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PaginationResult;
import doan.cuoiky.nhom1.dtos.reponse.user.BaseUserResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.user.UserResponseDTO;
import doan.cuoiky.nhom1.dtos.request.auth.ChangePasswordRequestDTO;
import doan.cuoiky.nhom1.dtos.request.user.ProfileUpdateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.user.UserCreateRequestDTO;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

  BaseResponse<BaseUserResponseDTO> getCurrentUserLogin();

  BaseResponse<Void> create(UserCreateRequestDTO request);

  BaseResponse<PaginationResult<UserResponseDTO.UserRolesResponse>> list(int page, int size);

  BaseResponse<BaseUserResponseDTO> updateProfile(ProfileUpdateRequestDTO request);

  BaseResponse<BaseUserResponseDTO> updateAvatar(MultipartFile file);

  BaseResponse<BaseUserResponseDTO> updateOperatorLogoUrl(MultipartFile file);

  BaseResponse<BaseUserResponseDTO> changePassword(ChangePasswordRequestDTO request);
}

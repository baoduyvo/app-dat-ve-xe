package doan.cuoiky.webmvc.services;

import doan.cuoiky.webmvc.apis.UserApi;
import doan.cuoiky.webmvc.config.APIClient;
import doan.cuoiky.webmvc.config.ApiExecutor;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.user.UserResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.admin.user.UserRolesResponse;
import doan.cuoiky.webmvc.dtos.request.admin.users.AdminCreateUserRequestDTO;
import org.springframework.stereotype.Service;

@Service("user")
public class UserService {

    private final UserApi userApi;

    public UserService() {
        this.userApi = APIClient
                .getClient()
                .create(UserApi.class);
    }

    public BaseResponse<Void> createAdminUser(AdminCreateUserRequestDTO req) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(userApi.createAdminUser(token, req));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<PaginationResult<UserRolesResponse>> getUsersPage(int page0, int size) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(userApi.getListUsers(token, page0, size));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}

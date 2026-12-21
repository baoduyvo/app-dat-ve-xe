package doan.cuoiky.webmvc.dtos.reponse.admin.user;

public class UserRolesResponse {
    private UserResponseDTO user;
    private String roleName;

    public UserRolesResponse(UserResponseDTO user, String roleName) {
        this.user = user;
        this.roleName = roleName;
    }

    public UserRolesResponse() {
    }

    public UserResponseDTO getUser() {
        return user;
    }

    public void setUser(UserResponseDTO user) {
        this.user = user;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }
}

package doan.cuoiky.webmvc.dtos.reponse.admin.user;

import java.util.UUID;

public class UserResponseDTO {

    private UUID uuid;
    private Long id;
    private String userName;
    private String email;
    private String fullName;
    private String avatarUrl;
    private String phoneNumber;
    private Boolean isActive;

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    // NoArgsConstructor
    public UserResponseDTO() {
    }

    // AllArgsConstructor
    public UserResponseDTO(UUID uuid,
                           Long id,
                           String userName,
                           String email,
                           String fullName,
                           String avatarUrl,
                           String phoneNumber,
                           Boolean isActive) {

        this.uuid = uuid;
        this.id = id;
        this.userName = userName;
        this.email = email;
        this.fullName = fullName;
        this.avatarUrl = avatarUrl;
        this.phoneNumber = phoneNumber;
        this.isActive = isActive;
    }

    // Getter & Setter
    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}

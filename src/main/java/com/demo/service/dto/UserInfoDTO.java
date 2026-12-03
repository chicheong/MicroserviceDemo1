package com.demo.service.dto;

import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.demo.domain.UserInfo} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserInfoDTO implements Serializable {

    private String id;

    private Long accountId;

    private Long shopId;

    private UserDTO user;

    private MyAccountDTO defaultAccount;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getShopId() {
        return shopId;
    }

    public void setShopId(Long shopId) {
        this.shopId = shopId;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public MyAccountDTO getDefaultAccount() {
        return defaultAccount;
    }

    public void setDefaultAccount(MyAccountDTO defaultAccount) {
        this.defaultAccount = defaultAccount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserInfoDTO)) {
            return false;
        }

        UserInfoDTO userInfoDTO = (UserInfoDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, userInfoDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserInfoDTO{" +
            "id='" + getId() + "'" +
            ", accountId=" + getAccountId() +
            ", shopId=" + getShopId() +
            ", user=" + getUser() +
            ", defaultAccount=" + getDefaultAccount() +
            "}";
    }
}

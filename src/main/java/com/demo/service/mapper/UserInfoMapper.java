package com.demo.service.mapper;

import com.demo.domain.MyAccount;
import com.demo.domain.User;
import com.demo.domain.UserInfo;
import com.demo.service.dto.MyAccountDTO;
import com.demo.service.dto.UserDTO;
import com.demo.service.dto.UserInfoDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link UserInfo} and its DTO {@link UserInfoDTO}.
 */
@Mapper(componentModel = "spring")
public interface UserInfoMapper extends EntityMapper<UserInfoDTO, UserInfo> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "defaultAccount", source = "defaultAccount", qualifiedByName = "myAccountId")
    UserInfoDTO toDto(UserInfo s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("myAccountId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    MyAccountDTO toDtoMyAccountId(MyAccount myAccount);
}

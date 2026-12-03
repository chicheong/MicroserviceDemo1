package com.demo.service.mapper;

import com.demo.domain.MyAccount;
import com.demo.service.dto.MyAccountDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link MyAccount} and its DTO {@link MyAccountDTO}.
 */
@Mapper(componentModel = "spring")
public interface MyAccountMapper extends EntityMapper<MyAccountDTO, MyAccount> {}

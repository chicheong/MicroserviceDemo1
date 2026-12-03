package com.demo.service.mapper;

import static com.demo.domain.UserInfoAsserts.*;
import static com.demo.domain.UserInfoTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserInfoMapperTest {

    private UserInfoMapper userInfoMapper;

    @BeforeEach
    void setUp() {
        userInfoMapper = new UserInfoMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getUserInfoSample1();
        var actual = userInfoMapper.toEntity(userInfoMapper.toDto(expected));
        assertUserInfoAllPropertiesEquals(expected, actual);
    }
}

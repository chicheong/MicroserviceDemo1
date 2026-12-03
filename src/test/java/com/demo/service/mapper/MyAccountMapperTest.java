package com.demo.service.mapper;

import static com.demo.domain.MyAccountAsserts.*;
import static com.demo.domain.MyAccountTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MyAccountMapperTest {

    private MyAccountMapper myAccountMapper;

    @BeforeEach
    void setUp() {
        myAccountMapper = new MyAccountMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getMyAccountSample1();
        var actual = myAccountMapper.toEntity(myAccountMapper.toDto(expected));
        assertMyAccountAllPropertiesEquals(expected, actual);
    }
}

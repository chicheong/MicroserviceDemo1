package com.demo.domain;

import static com.demo.domain.MyAccountTestSamples.*;
import static com.demo.domain.UserInfoTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.demo.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class MyAccountTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(MyAccount.class);
        MyAccount myAccount1 = getMyAccountSample1();
        MyAccount myAccount2 = new MyAccount();
        assertThat(myAccount1).isNotEqualTo(myAccount2);

        myAccount2.setId(myAccount1.getId());
        assertThat(myAccount1).isEqualTo(myAccount2);

        myAccount2 = getMyAccountSample2();
        assertThat(myAccount1).isNotEqualTo(myAccount2);
    }

    @Test
    void userInfoTest() {
        MyAccount myAccount = getMyAccountRandomSampleGenerator();
        UserInfo userInfoBack = getUserInfoRandomSampleGenerator();

        myAccount.setUserInfo(userInfoBack);
        assertThat(myAccount.getUserInfo()).isEqualTo(userInfoBack);
        assertThat(userInfoBack.getDefaultAccount()).isEqualTo(myAccount);

        myAccount.userInfo(null);
        assertThat(myAccount.getUserInfo()).isNull();
        assertThat(userInfoBack.getDefaultAccount()).isNull();
    }
}

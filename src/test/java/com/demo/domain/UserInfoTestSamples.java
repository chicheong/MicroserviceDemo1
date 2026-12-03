package com.demo.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class UserInfoTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static UserInfo getUserInfoSample1() {
        return new UserInfo().id("id1").accountId(1L).shopId(1L);
    }

    public static UserInfo getUserInfoSample2() {
        return new UserInfo().id("id2").accountId(2L).shopId(2L);
    }

    public static UserInfo getUserInfoRandomSampleGenerator() {
        return new UserInfo().id(UUID.randomUUID().toString()).accountId(longCount.incrementAndGet()).shopId(longCount.incrementAndGet());
    }
}

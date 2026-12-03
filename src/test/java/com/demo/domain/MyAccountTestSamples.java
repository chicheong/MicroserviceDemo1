package com.demo.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class MyAccountTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static MyAccount getMyAccountSample1() {
        return new MyAccount().id(1L);
    }

    public static MyAccount getMyAccountSample2() {
        return new MyAccount().id(2L);
    }

    public static MyAccount getMyAccountRandomSampleGenerator() {
        return new MyAccount().id(longCount.incrementAndGet());
    }
}

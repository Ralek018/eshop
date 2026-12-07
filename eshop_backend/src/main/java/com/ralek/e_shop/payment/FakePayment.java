package com.ralek.e_shop.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;


@Component
public class FakePayment {

    private static final Logger log = LoggerFactory.getLogger(FakePayment.class);
    private static final int APPROVAL_PERCENT = 80;

    public boolean charge(BigDecimal amount, String currency) {
        boolean approved = ThreadLocalRandom.current().nextInt(100) < APPROVAL_PERCENT;
        log.info("Fake payment of {} {}: {}", amount, currency, approved ? "approved" : "declined");
        return approved;
    }
}
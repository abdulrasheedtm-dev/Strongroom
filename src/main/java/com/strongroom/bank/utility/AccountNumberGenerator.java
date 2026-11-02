package com.strongroom.bank.utility;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class AccountNumberGenerator {
    private static final SecureRandom number = new SecureRandom();

    public String generate() {
        StringBuilder st = new StringBuilder(14);
        for (int i = 0; i < 12; i++) {
            st.append(number.nextInt(10));
        }
        return "SR" + st;
    }
}

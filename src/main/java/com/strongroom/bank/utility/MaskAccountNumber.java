package com.strongroom.bank.utility;

import com.strongroom.bank.exception.BadRequestException;
import org.springframework.util.StringUtils;

public final class MaskAccountNumber {
    private MaskAccountNumber() {

    }

    public static String mask(String accountNumber) {
        if (!StringUtils.hasText(accountNumber)) {
            throw new BadRequestException("Account Number is required");
        }
        String extractDigits = accountNumber.replaceAll("\\D", "");
        int length = extractDigits.length();
        if (length < 4) {
            throw new BadRequestException("Invalid account number");
        }
        String lastFour = extractDigits.substring(length - 4);
        return lastFour;
    }
}

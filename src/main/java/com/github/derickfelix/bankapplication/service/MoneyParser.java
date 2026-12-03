package com.github.derickfelix.bankapplication.service;

import java.math.BigDecimal;

public final class MoneyParser {

    private static final int MAX_DECIMALS = 2;

    private MoneyParser() {
    }

    public static BigDecimal parsePositive(String text) {
        if (text == null || text.isBlank()) {
            throw new ValidationException("Please enter an amount.");
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidationException("'" + text.trim() + "' is not a valid amount.");
        }
        if (amount.signum() <= 0) {
            throw new ValidationException("The amount must be greater than zero.");
        }
        if (amount.stripTrailingZeros().scale() > MAX_DECIMALS) {
            throw new ValidationException("The amount cannot have more than 2 decimals.");
        }
        return amount.setScale(MAX_DECIMALS);
    }
}

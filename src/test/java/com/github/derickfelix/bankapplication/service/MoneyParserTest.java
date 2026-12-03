package com.github.derickfelix.bankapplication.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class MoneyParserTest {

    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource(delimiter = '|', value = {
        "0.01   | 0.01",
        "1      | 1.00",
        "  42.5 | 42.50",
        "'7,25' | 7.25",
        "1000000 | 1000000.00"
    })
    void validAmounts_areParsed(String text, BigDecimal expected) {
        assertEquals(expected, MoneyParser.parsePositive(text));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "0", "0.00", "-5", "1.234", "12a", "--1"})
    void invalidAmounts_areRejected(String text) {
        assertThrows(ValidationException.class, () -> MoneyParser.parsePositive(text));
    }
}

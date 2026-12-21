package ru.itmo.web.lab4;

import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AreaCheckerTest {
    @ParameterizedTest
    @CsvSource({
        "-1, 0, 2, true",
        "-1, 0.00000000001, 2, false",
        "-0.5, 0.5, 2, true",
        "-0.5, 0.50000000001, 2, false",
        "0.6, 0.8, 2, true",
        "0.6, 0.80000000000000000001, 2, false",
        "2, -1, 2, true",
        "2.00001, -1, 2, false",
        "1, -1.00001, 2, false",
        "-0.1, -0.1, 2, false",
        "0, 0, 1, true",
        "0, 2.5, 5, true",
        "0, 2.500001, 5, false",
        "-2.5, 0, 5, true",
        "5, -2.5, 5, true"
    })
    void checksArea(String x, String y, String r, boolean expected) {
        assertEquals(expected, AreaChecker.isHit(new BigDecimal(x), new BigDecimal(y), new BigDecimal(r)));
    }
}

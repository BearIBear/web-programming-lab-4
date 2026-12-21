package ru.itmo.web.lab4;

import org.junit.jupiter.api.Test;
import org.springframework.util.LinkedMultiValueMap;
import static org.junit.jupiter.api.Assertions.*;

class PointInputTest {
    private LinkedMultiValueMap<String, String> parameters(String x, String y, String r) {
        var params = new LinkedMultiValueMap<String, String>();
        params.add("x", x);
        params.add("y", y);
        params.add("r", r);
        return params;
    }

    @Test
    void acceptsDecimalComma() {
        var point = PointInput.read(parameters("-5", "2,999999999999999999999", "5"), false);
        assertEquals("2.999999999999999999999", point.y().toPlainString());
    }

    @Test
    void rejectsInvalidFormValues() {
        assertThrows(IllegalArgumentException.class, () -> PointInput.read(parameters("0.5", "0", "2"), false));
        assertThrows(IllegalArgumentException.class, () -> PointInput.read(parameters("0", "3", "2"), false));
        assertThrows(IllegalArgumentException.class, () -> PointInput.read(parameters("0", "-3", "2"), false));
        assertThrows(IllegalArgumentException.class, () -> PointInput.read(parameters("0", "NaN", "2"), false));
        assertThrows(IllegalArgumentException.class, () -> PointInput.read(parameters("0", "0", "2.5"), false));
        assertThrows(IllegalArgumentException.class, () -> PointInput.read(parameters("0", "0", "6"), false));
    }

    @Test
    void rejectsDuplicateAndMissingValues() {
        var params = parameters("0", "0", "1");
        params.add("x", "1");
        assertThrows(IllegalArgumentException.class, () -> PointInput.read(params, false));
        params.remove("x");
        assertThrows(IllegalArgumentException.class, () -> PointInput.read(params, false));
    }

    @Test
    void graphSupportsContinuousCoordinates() {
        assertDoesNotThrow(() -> PointInput.read(parameters("5.5", "-6", "5"), true));
        assertThrows(IllegalArgumentException.class, () -> PointInput.read(parameters("6.0001", "0", "5"), true));
    }
}

package ru.itmo.web.lab4;

import java.util.List;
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
        var point = PointInput.readForm(parameters("-5", "2,999999999999999999999", "5")).get(0);
        assertEquals("2.999999999999999999999", point.y().toPlainString());
    }

    @Test
    void acceptsAllNineCheckboxes() {
        var params = parameters("-5", "0.5", "2");
        for (String x : List.of("-4", "-3", "-2", "-1", "0", "1", "2", "3")) {
            params.add("x", x);
        }
        var points = PointInput.readForm(params);
        assertEquals(9, points.size());
        for (int i = 0; i < points.size(); i++) {
            assertEquals(Integer.toString(i - 5), points.get(i).x().toPlainString());
            assertEquals("0.5", points.get(i).y().toPlainString());
            assertEquals("2", points.get(i).r().toPlainString());
        }
    }

    @Test
    void rejectsInvalidFormValues() {
        assertThrows(IllegalArgumentException.class, () -> PointInput.readForm(parameters("0.5", "0", "2")));
        assertThrows(IllegalArgumentException.class, () -> PointInput.readForm(parameters("0", "3", "2")));
        assertThrows(IllegalArgumentException.class, () -> PointInput.readForm(parameters("0", "-3", "2")));
        assertThrows(IllegalArgumentException.class, () -> PointInput.readForm(parameters("0", "NaN", "2")));
        assertThrows(IllegalArgumentException.class, () -> PointInput.readForm(parameters("0", "0", "2.5")));
        assertThrows(IllegalArgumentException.class, () -> PointInput.readForm(parameters("0", "0", "6")));
        var params = parameters("0", "0", "2");
        params.add("x", "4");
        assertThrows(IllegalArgumentException.class, () -> PointInput.readForm(params));
    }

    @Test
    void rejectsDuplicateAndMissingValues() {
        var params = parameters("0", "0", "1");
        params.add("x", "0.0");
        assertThrows(IllegalArgumentException.class, () -> PointInput.readForm(params));
        params.remove("x");
        assertThrows(IllegalArgumentException.class, () -> PointInput.readForm(params));

        var duplicateY = parameters("0", "0", "1");
        duplicateY.add("y", "1");
        assertThrows(IllegalArgumentException.class, () -> PointInput.readForm(duplicateY));
        var duplicateR = parameters("0", "0", "1");
        duplicateR.add("r", "2");
        assertThrows(IllegalArgumentException.class, () -> PointInput.readForm(duplicateR));
    }

    @Test
    void graphSupportsContinuousCoordinatesButOnlyOnePoint() {
        assertDoesNotThrow(() -> PointInput.readGraph(parameters("5.5", "-6", "5")));
        assertThrows(IllegalArgumentException.class, () -> PointInput.readGraph(parameters("6.0001", "0", "5")));
        var params = parameters("0", "0", "1");
        params.add("x", "1");
        assertThrows(IllegalArgumentException.class, () -> PointInput.readGraph(params));
    }
}

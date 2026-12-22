package ru.itmo.web.lab4;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HistoryBeanTest {
    private PointInput point(String x, String y, String r) {
        return new PointInput(new BigDecimal(x), new BigDecimal(y), new BigDecimal(r));
    }

    @Test
    void countsAndClearsAllPoints() {
        HistoryBean history = new HistoryBean();
        assertEquals(0, history.snapshot().total());
        history.add(point("0", "0", "2"));
        history.add(point("-1", "-1", "2"));

        var snapshot = history.snapshot();
        assertEquals(2, snapshot.total());
        assertEquals(1, snapshot.hits());
        assertEquals(1, snapshot.misses());
        assertFalse(snapshot.results().get(0).isHit());

        history.clear();
        assertEquals(0, history.snapshot().total());
        assertNotEquals("Ещё не очищалось", history.snapshot().lastCleared());
        assertEquals(2, snapshot.total());
    }

    @Test
    void countsAllPointsFromOneForm() {
        var history = new HistoryBean();
        var results = history.addAll(List.of(point("-5", "0", "2"),
                point("0", "0", "2"), point("2", "0", "2")));
        assertEquals(3, results.size());
        assertEquals(3, history.snapshot().total());
        assertEquals(2, history.snapshot().hits());
        assertEquals(1, history.snapshot().misses());
    }
}

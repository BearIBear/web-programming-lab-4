package ru.itmo.web.lab4;

import java.math.BigDecimal;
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
}

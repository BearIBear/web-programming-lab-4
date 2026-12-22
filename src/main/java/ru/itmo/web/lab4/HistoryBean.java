package ru.itmo.web.lab4;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import org.springframework.stereotype.Component;

@Component
public class HistoryBean {
    private final List<PointResult> results = new ArrayList<>();
    private final ReentrantLock lock = new ReentrantLock();
    private LocalDateTime lastCleared;

    public PointResult add(PointInput point) {
        return addAll(List.of(point)).get(0);
    }

    public List<PointResult> addAll(List<PointInput> points) {
        List<PointResult> batch = new ArrayList<>();
        for (PointInput point : points) {
            batch.add(new PointResult(point));
        }

        // сохраняем все X из одной формы вместе
        lock.lock();
        try {
            results.addAll(0, batch);
            return List.copyOf(batch);
        } finally {
            lock.unlock();
        }
    }

    public void clear() {
        lock.lock();
        try {
            results.clear();
            lastCleared = LocalDateTime.now(ZoneId.of("Europe/Moscow"));
        } finally {
            lock.unlock();
        }
    }

    public Snapshot snapshot() {
        lock.lock();
        try {
            int hits = 0;
            for (PointResult result : results) {
                if (result.isHit()) {
                    hits++;
                }
            }

            // список и статистика должны описывать одно состояние
            String date = lastCleared == null ? "Ещё не очищалось"
                    : lastCleared.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
            return new Snapshot(List.copyOf(results), hits, date);
        } finally {
            lock.unlock();
        }
    }

    public record Snapshot(List<PointResult> results, int hits, String lastCleared) {
        public int total() {
            return results.size();
        }

        public int misses() {
            return total() - hits;
        }
    }
}

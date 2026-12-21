package ru.itmo.web.lab4;

public class PointResult {
    private final String x;
    private final String y;
    private final String r;
    private final boolean hit;

    public PointResult(PointInput point) {
        x = point.x().toPlainString();
        y = point.y().toPlainString();
        r = point.r().toPlainString();
        hit = AreaChecker.isHit(point.x(), point.y(), point.r());
    }

    public String getX() {
        return x;
    }

    public String getY() {
        return y;
    }

    public String getR() {
        return r;
    }

    public boolean isHit() {
        return hit;
    }
}

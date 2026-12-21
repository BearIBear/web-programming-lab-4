package ru.itmo.web.lab4;

import java.math.BigDecimal;

public final class AreaChecker {
    private AreaChecker() {
    }

    public static boolean isHit(BigDecimal x, BigDecimal y, BigDecimal r) {
        BigDecimal halfR = r.divide(BigDecimal.valueOf(2));

        // наклонная сторона проходит через (-R/2, 0) и (0, R/2)
        boolean inTriangle = x.signum() <= 0 && x.compareTo(halfR.negate()) >= 0
                && y.signum() >= 0 && y.compareTo(x.add(halfR)) <= 0;

        BigDecimal distanceSquared = x.multiply(x).add(y.multiply(y));
        boolean inCircle = x.signum() >= 0 && y.signum() >= 0
                && distanceSquared.compareTo(halfR.multiply(halfR)) <= 0;

        boolean inRectangle = x.signum() >= 0 && x.compareTo(r) <= 0
                && y.signum() <= 0 && y.compareTo(halfR.negate()) >= 0;

        return inTriangle || inCircle || inRectangle;
    }
}

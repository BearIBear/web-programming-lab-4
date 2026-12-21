package ru.itmo.web.lab4;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.util.MultiValueMap;

public record PointInput(BigDecimal x, BigDecimal y, BigDecimal r) {
    public static final List<Integer> X_VALUES = List.of(-5, -4, -3, -2, -1, 0, 1, 2, 3);
    public static final List<Integer> R_VALUES = List.of(1, 2, 3, 4, 5);
    public static final int GRAPH_LIMIT = 6;
    public static final int MAX_LENGTH = 128;

    private static final Pattern DECIMAL = Pattern.compile("-?[0-9]+(\\.[0-9]+)?");

    public static PointInput read(MultiValueMap<String, String> parameters, boolean graph) {
        BigDecimal x = readNumber(parameters, "x");
        BigDecimal y = readNumber(parameters, "y");
        BigDecimal r = readNumber(parameters, "r");

        if (!isAllowed(r, R_VALUES)) {
            throw new IllegalArgumentException("Выберите R от 1 до 5");
        }

        if (graph) {
            BigDecimal limit = BigDecimal.valueOf(GRAPH_LIMIT);
            if (x.abs().compareTo(limit) > 0 || y.abs().compareTo(limit) > 0) {
                throw new IllegalArgumentException("Точка находится за пределами графика");
            }
        } else {
            if (!isAllowed(x, X_VALUES)) {
                throw new IllegalArgumentException("Выберите одно допустимое значение X");
            }
            if (y.abs().compareTo(BigDecimal.valueOf(3)) >= 0) {
                throw new IllegalArgumentException("Y должен быть строго между -3 и 3");
            }
        }

        return new PointInput(x, y, r);
    }

    private static BigDecimal readNumber(MultiValueMap<String, String> parameters, String name) {
        List<String> values = parameters.get(name);
        if (values == null || values.size() != 1) {
            throw new IllegalArgumentException("Укажите одно значение " + name.toUpperCase());
        }

        String value = values.get(0);
        // ограничиваем длину записи, а не количество дробных знаков
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Слишком длинное число");
        }
        value = value.trim().replace(',', '.');
        if (!DECIMAL.matcher(value).matches()) {
            throw new IllegalArgumentException("Некорректное число " + name.toUpperCase());
        }
        return new BigDecimal(value).stripTrailingZeros();
    }

    private static boolean isAllowed(BigDecimal value, List<Integer> allowed) {
        for (int number : allowed) {
            if (value.compareTo(BigDecimal.valueOf(number)) == 0) {
                return true;
            }
        }
        return false;
    }
}

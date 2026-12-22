package ru.itmo.web.lab4;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.util.MultiValueMap;

public record PointInput(BigDecimal x, BigDecimal y, BigDecimal r) {
    public static final List<Integer> X_VALUES = List.of(-5, -4, -3, -2, -1, 0, 1, 2, 3);
    public static final List<Integer> R_VALUES = List.of(1, 2, 3, 4, 5);
    public static final int GRAPH_LIMIT = 6;
    public static final int MAX_LENGTH = 128;

    private static final Pattern DECIMAL = Pattern.compile("-?[0-9]+(\\.[0-9]+)?");

    public static List<PointInput> readForm(MultiValueMap<String, String> parameters) {
        BigDecimal y = readNumber(parameters, "y");
        BigDecimal r = readRadius(parameters);

        if (y.abs().compareTo(BigDecimal.valueOf(3)) >= 0) {
            throw new IllegalArgumentException("Y должен быть строго между -3 и 3");
        }

        List<String> values = parameters.get("x");
        if (values == null || values.isEmpty() || values.size() > X_VALUES.size()) {
            throw new IllegalArgumentException("Выберите хотя бы одно допустимое значение X");
        }

        List<PointInput> points = new ArrayList<>();
        Set<BigDecimal> selected = new HashSet<>();
        for (String value : values) {
            BigDecimal x = parseNumber(value, "x");
            if (!isAllowed(x, X_VALUES) || !selected.add(x)) {
                throw new IllegalArgumentException("Выберите допустимые значения X без повторов");
            }
            points.add(new PointInput(x, y, r));
        }

        return points;
    }

    public static PointInput readGraph(MultiValueMap<String, String> parameters) {
        BigDecimal x = readNumber(parameters, "x");
        BigDecimal y = readNumber(parameters, "y");
        BigDecimal r = readRadius(parameters);

        BigDecimal limit = BigDecimal.valueOf(GRAPH_LIMIT);
        if (x.abs().compareTo(limit) > 0 || y.abs().compareTo(limit) > 0) {
            throw new IllegalArgumentException("Точка находится за пределами графика");
        }
        return new PointInput(x, y, r);
    }

    private static BigDecimal readRadius(MultiValueMap<String, String> parameters) {
        BigDecimal r = readNumber(parameters, "r");
        if (!isAllowed(r, R_VALUES)) {
            throw new IllegalArgumentException("Выберите R от 1 до 5");
        }
        return r;
    }

    private static BigDecimal readNumber(MultiValueMap<String, String> parameters, String name) {
        List<String> values = parameters.get(name);
        if (values == null || values.size() != 1) {
            throw new IllegalArgumentException("Укажите одно значение " + name.toUpperCase());
        }
        return parseNumber(values.get(0), name);
    }

    private static BigDecimal parseNumber(String value, String name) {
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

package ua.kpi.prokopenko.library;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BookValidator {
    public static final int MIN_YEAR = 1450;
    public static final int MAX_PAGES = 10000;
    public static final int MAX_TEXT = 100;

    public enum Field { TITLE, AUTHOR, YEAR, PAGES }

    private BookValidator() { }

    public static Map<Field, String> validate(String title, String author,
                                              String year, String pages, int currentYear) {
        Map<Field, String> errors = new LinkedHashMap<>();

        String t = title.trim();
        if (t.isEmpty()) {
            errors.put(Field.TITLE, "Вкажіть назву");
        } else if (t.length() > MAX_TEXT) {
            errors.put(Field.TITLE, "Не більше 100 символів");
        }

        String a = author.trim();
        if (a.isEmpty()) {
            errors.put(Field.AUTHOR, "Вкажіть автора");
        } else if (a.length() > MAX_TEXT) {
            errors.put(Field.AUTHOR, "Не більше 100 символів");
        } else if (!a.matches(".*\\p{L}.*")) {
            errors.put(Field.AUTHOR, "Ім'я автора має містити літери");
        }

        int y = parseNumber(year);
        if (y < MIN_YEAR || y > currentYear) {
            errors.put(Field.YEAR, "Рік від " + MIN_YEAR + " до " + currentYear);
        }

        int p = parseNumber(pages);
        if (p < 1 || p > MAX_PAGES) {
            errors.put(Field.PAGES, "Сторінок від 1 до " + MAX_PAGES);
        }
        return errors;
    }

    public static int parseNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}

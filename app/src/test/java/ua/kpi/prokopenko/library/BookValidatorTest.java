package ua.kpi.prokopenko.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Map;

public class BookValidatorTest {

    private static Map<BookValidator.Field, String> check(String t, String a, String y, String p) {
        return BookValidator.validate(t, a, y, p, 2026);
    }

    @Test
    public void correctDataHasNoErrors() {
        assertTrue(check("Кобзар", "Тарас Шевченко", "1840", "114").isEmpty());
    }

    @Test
    public void emptyFieldsGiveFourErrors() {
        assertEquals(4, check("   ", "", "", "").size());
    }

    @Test
    public void yearBoundaries() {
        assertTrue(check("A", "B", "1450", "1").isEmpty());
        assertTrue(check("A", "B", "2026", "1").isEmpty());
        assertTrue(check("A", "B", "1449", "1").containsKey(BookValidator.Field.YEAR));
        assertTrue(check("A", "B", "2027", "1").containsKey(BookValidator.Field.YEAR));
    }

    @Test
    public void pagesBoundaries() {
        assertTrue(check("A", "B", "2000", "10000").isEmpty());
        assertTrue(check("A", "B", "2000", "0").containsKey(BookValidator.Field.PAGES));
        assertTrue(check("A", "B", "2000", "10001").containsKey(BookValidator.Field.PAGES));
    }

    @Test
    public void notANumberAndHugeNumberAreRejected() {
        assertEquals(-1, BookValidator.parseNumber("abc"));
        assertEquals(-1, BookValidator.parseNumber("99999999999"));
    }

    @Test
    public void authorMustContainLetters() {
        assertTrue(check("A", "12345", "2000", "10").containsKey(BookValidator.Field.AUTHOR));
    }
}

package com.printxpress.app.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDate;

public class ValidatorTest {

    // ---- phone numbers
    @Test
    public void normalizePhone_handlesCountryCodeAndSeparators() {
        assertEquals("0771234567", Validator.normalizePhone("+94 77 123 4567"));
        assertEquals("0771234567", Validator.normalizePhone("94771234567"));
        assertEquals("0771234567", Validator.normalizePhone("077-123-4567"));
    }

    @Test
    public void isPhone_acceptsSriLankanMobilesOnly() {
        assertTrue(Validator.isPhone("0771234567"));
        assertTrue(Validator.isPhone("+94 71 555 0000"));
        assertFalse(Validator.isPhone("0112345678"));   // landline
        assertFalse(Validator.isPhone("07712345"));     // too short
        assertFalse(Validator.isPhone("abcdefghij"));
        assertFalse(Validator.isPhone(""));
    }

    // ---- email
    @Test
    public void isEmail_checksBasicShape() {
        assertTrue(Validator.isEmail("thilo@example.com"));
        assertTrue(Validator.isEmail("  first.last+tag@mail.co.lk "));
        assertFalse(Validator.isEmail("thilo@"));
        assertFalse(Validator.isEmail("thilo.example.com"));
        assertFalse(Validator.isEmail("a@b"));
        assertFalse(Validator.isEmail(null));
    }

    @Test
    public void checkEmail_optionalFieldMayBeEmpty() {
        assertNull(Validator.checkEmail("", false));
        assertNotNull(Validator.checkEmail("", true));
        assertNotNull(Validator.checkEmail("nope", false));
    }

    // ---- password
    @Test
    public void checkPassword_enforcesLengthLetterAndDigit() {
        assertNull(Validator.checkPassword("Secret123"));
        assertNotNull(Validator.checkPassword(""));
        assertNotNull(Validator.checkPassword("short1"));
        assertNotNull(Validator.checkPassword("allletters"));
        assertNotNull(Validator.checkPassword("12345678"));
        assertNotNull(Validator.checkPassword("has space 1a"));
    }

    @Test
    public void checkPasswordMatch_mustBeIdentical() {
        assertNull(Validator.checkPasswordMatch("abc12345", "abc12345"));
        assertNotNull(Validator.checkPasswordMatch("abc12345", "abc12346"));
    }

    // ---- name
    @Test
    public void checkName_allowsLettersSpacesAndDots() {
        assertNull(Validator.checkName("Thilosha Selvakumar"));
        assertNull(Validator.checkName("K. D. Perera"));
        assertNotNull(Validator.checkName(""));
        assertNotNull(Validator.checkName("Al"));
        assertNotNull(Validator.checkName("User123"));
    }

    // ---- quantity
    @Test
    public void checkQuantity_respectsProductLimits() {
        assertNull(Validator.checkQuantity("100", 100, 5000));
        assertNull(Validator.checkQuantity("5000", 100, 5000));
        assertEquals("Minimum order is 100", Validator.checkQuantity("99", 100, 5000));
        assertEquals("Maximum per order is 5000", Validator.checkQuantity("5001", 100, 5000));
        assertNotNull(Validator.checkQuantity("", 1, 10));
        assertNotNull(Validator.checkQuantity("ten", 1, 10));
        assertNotNull(Validator.checkQuantity("2.5", 1, 10));
        assertNotNull(Validator.checkQuantity("-3", 1, 10));
    }

    // ---- address
    @Test
    public void checkPostalCode_mustBeFiveDigits() {
        assertNull(Validator.checkPostalCode("00300"));
        assertNotNull(Validator.checkPostalCode("300"));
        assertNotNull(Validator.checkPostalCode("ABCDE"));
        assertNotNull(Validator.checkPostalCode(""));
    }

    @Test
    public void checkAddressLine_rejectsEmptyAndTiny() {
        assertNull(Validator.checkAddressLine("45 Galle Road"));
        assertNotNull(Validator.checkAddressLine(""));
        assertNotNull(Validator.checkAddressLine("abc"));
    }

    // ---- custom text and dates
    @Test
    public void checkCustomText_limitsLength() {
        assertNull(Validator.checkCustomText("Hello", 200));
        assertNull(Validator.checkCustomText(null, 200));
        StringBuilder tooLong = new StringBuilder();
        for (int i = 0; i < 201; i++) tooLong.append('x');
        assertNotNull(Validator.checkCustomText(tooLong.toString(), 200));
    }

    @Test
    public void checkScheduleDate_enforcesWindow() {
        LocalDate earliest = LocalDate.of(2026, 10, 6);
        LocalDate latest = LocalDate.of(2026, 12, 3);
        assertNull(Validator.checkScheduleDate(LocalDate.of(2026, 10, 6), earliest, latest));
        assertNull(Validator.checkScheduleDate(LocalDate.of(2026, 12, 3), earliest, latest));
        assertNotNull(Validator.checkScheduleDate(LocalDate.of(2026, 10, 5), earliest, latest));
        assertNotNull(Validator.checkScheduleDate(LocalDate.of(2026, 12, 4), earliest, latest));
        assertNotNull(Validator.checkScheduleDate(null, earliest, latest));
    }
}

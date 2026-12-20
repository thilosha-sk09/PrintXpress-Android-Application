package com.printxpress.app.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PasswordUtilsTest {

    @Test
    public void sameSaltAndPassword_giveSameHash() {
        String salt = PasswordUtils.newSalt();
        assertEquals(PasswordUtils.hash("Secret123", salt), PasswordUtils.hash("Secret123", salt));
    }

    @Test
    public void differentSalts_giveDifferentHashes() {
        String a = PasswordUtils.hash("Secret123", PasswordUtils.newSalt());
        String b = PasswordUtils.hash("Secret123", PasswordUtils.newSalt());
        assertNotEquals(a, b);
    }

    @Test
    public void hashIsNeverThePlainPassword() {
        String salt = PasswordUtils.newSalt();
        assertNotEquals("Secret123", PasswordUtils.hash("Secret123", salt));
    }

    @Test
    public void matches_acceptsRightAndRejectsWrongPassword() {
        String salt = PasswordUtils.newSalt();
        String hash = PasswordUtils.hash("Secret123", salt);
        assertTrue(PasswordUtils.matches("Secret123", salt, hash));
        assertFalse(PasswordUtils.matches("secret123", salt, hash));
        assertFalse(PasswordUtils.matches("", salt, hash));
    }
}

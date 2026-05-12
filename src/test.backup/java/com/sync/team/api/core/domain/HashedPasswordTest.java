package com.sync.team.api.core.domain;

import com.sync.team.api.core.domain.user.HashedPassword;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class HashedPasswordTest {

    @Test
    public void hashedPasswordOnSuccess() {
        String hashedValue = "$2a$10$N9qo8uLOickgx2ZMRZoMye";
        HashedPassword hashedPassword = HashedPassword.of(hashedValue);
        String expectedValue = hashedValue;

        Assertions.assertEquals(expectedValue, hashedPassword.getValue());
    }

    @Test
    public void hashedPasswordOnSuccessWithBcryptFormat() {
        String bcryptHash = "$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj5kC5.LR5q6";
        HashedPassword hashedPassword = HashedPassword.of(bcryptHash);
        Assertions.assertEquals(bcryptHash, hashedPassword.getValue());
    }

    @Test
    public void hashedPasswordOnSuccessWithDifferentRounds() {
        String bcryptWithDifferentRounds = "$2y$15$abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ12";
        HashedPassword hashedPassword = HashedPassword.of(bcryptWithDifferentRounds);
        Assertions.assertEquals(bcryptWithDifferentRounds, hashedPassword.getValue());
    }

    @Test
    public void hashedPasswordOnSuccessWithLongHash() {
        String longHash = "$2a$10$abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
        HashedPassword hashedPassword = HashedPassword.of(longHash);
        Assertions.assertEquals(longHash, hashedPassword.getValue());
    }

    @Test
    public void hashedPasswordOnSuccessWithShortHash() {
        String shortHash = "simpleHash123";
        HashedPassword hashedPassword = HashedPassword.of(shortHash);
        Assertions.assertEquals(shortHash, hashedPassword.getValue());
    }

    @Test
    public void hashedPasswordOnSuccessWithSpecialCharacters() {
        String hashWithSpecialChars = "$2a$10$N9qo8uLO.ickgx/2ZMRZoMye+IjKJ/JK=LMNw";
        HashedPassword hashedPassword = HashedPassword.of(hashWithSpecialChars);
        Assertions.assertEquals(hashWithSpecialChars, hashedPassword.getValue());
    }

    @Test
    public void hashedPasswordOnSuccessWithNumbers() {
        String hashWithNumbers = "123456789abcdef";
        HashedPassword hashedPassword = HashedPassword.of(hashWithNumbers);
        Assertions.assertEquals(hashWithNumbers, hashedPassword.getValue());
    }

    @Test
    public void hashedPasswordOnSuccessWithMixedCase() {
        String mixedCaseHash = "AbCdEfGhIjKlMnOpQrStUvWxYz";
        HashedPassword hashedPassword = HashedPassword.of(mixedCaseHash);
        Assertions.assertEquals(mixedCaseHash, hashedPassword.getValue());
    }

    @Test
    public void hashedPasswordOnFailedWithNullValue() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            HashedPassword.of(null);
        });

        Assertions.assertTrue(exception.getMessage().contains("Hashed Password can't be null or empty"));
    }

    @Test
    public void hashedPasswordOnFailedWithEmptyString() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            HashedPassword.of("");
        });

        Assertions.assertTrue(exception.getMessage().contains("Hashed Password can't be null or empty"));
    }

    @Test
    public void hashedPasswordOnFailedWithBlankString() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            HashedPassword.of("   ");
        });

        Assertions.assertTrue(exception.getMessage().contains("Hashed Password can't be null or empty"));
    }

    @Test
    public void hashedPasswordOnFailedWithWhitespaceOnly() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            HashedPassword.of("\t\n\r");
        });

        Assertions.assertTrue(exception.getMessage().contains("Hashed Password can't be null or empty"));
    }

    @Test
    public void hashedPasswordOnFailedWithTabsAndSpaces() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            HashedPassword.of("\t   \n   \r");
        });

        Assertions.assertTrue(exception.getMessage().contains("Hashed Password can't be null or empty"));
    }
}
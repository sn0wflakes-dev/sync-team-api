package com.sync.team.api.core.domain;

import com.sync.team.api.core.domain.user.Email;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class EmailTest {

    @Test
    public void emailOnSuccess() {
        Email email = Email.of("user@example.com");
        String expectedValue = "user@example.com";

        Assertions.assertEquals(expectedValue, email.getValue());
    }

    @Test
    public void emailOnSuccessWithSubdomain() {
        Email email = Email.of("user@mail.example.com");
        Assertions.assertEquals("user@mail.example.com", email.getValue());
    }

    @Test
    public void emailOnSuccessWithNumbers() {
        Email email = Email.of("user123@example.com");
        Assertions.assertEquals("user123@example.com", email.getValue());
    }

    @Test
    public void emailOnSuccessWithDotsInUsername() {
        Email email = Email.of("user.name@example.com");
        Assertions.assertEquals("user.name@example.com", email.getValue());
    }

    @Test
    public void emailOnSuccessWithPlusSign() {
        Email email = Email.of("user+tag@example.com");
        Assertions.assertEquals("user+tag@example.com", email.getValue());
    }

    @Test
    public void emailOnSuccessWithHyphenInUsername() {
        Email email = Email.of("user-name@example.com");
        Assertions.assertEquals("user-name@example.com", email.getValue());
    }

    @Test
    public void emailOnSuccessWithUnderscoreInUsername() {
        Email email = Email.of("user_name@example.com");
        Assertions.assertEquals("user_name@example.com", email.getValue());
    }

    @Test
    public void emailOnSuccessWithPercentInUsername() {
        Email email = Email.of("user%name@example.com");
        Assertions.assertEquals("user%name@example.com", email.getValue());
    }

    @Test
    public void emailOnSuccessWithHyphenInDomain() {
        Email email = Email.of("user@my-domain.com");
        Assertions.assertEquals("user@my-domain.com", email.getValue());
    }

    @Test
    public void emailOnSuccessWithLongTLD() {
        Email email = Email.of("user@example.museum");
        Assertions.assertEquals("user@example.museum", email.getValue());
    }

    @Test
    public void emailOnSuccessWithMinimumLength() {
        Email email = Email.of("a@b.co");
        Assertions.assertEquals("a@b.co", email.getValue());
    }

    @Test
    public void emailOnSuccessWithCaseInsensitive() {
        Email email = Email.of("USER@EXAMPLE.COM");
        Assertions.assertEquals("USER@EXAMPLE.COM", email.getValue());
    }

    @Test
    public void emailOnFailedWithNullValue() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of(null);
        });

        Assertions.assertTrue(exception.getMessage().contains("Email can't be null or empty"));
    }

    @Test
    public void emailOnFailedWithEmptyString() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("");
        });

        Assertions.assertTrue(exception.getMessage().contains("Email can't be null or empty"));
    }

    @Test
    public void emailOnFailedWithBlankString() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("   ");
        });

        Assertions.assertTrue(exception.getMessage().contains("Email can't be null or empty"));
    }

    @Test
    public void emailOnFailedWithoutAtSymbol() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("userexample.com");
        });

        Assertions.assertTrue(exception.getMessage().contains("Invalid email format, expected format: user@example.com"));
    }

    @Test
    public void emailOnFailedWithoutDomain() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("user@");
        });

        Assertions.assertTrue(exception.getMessage().contains("Invalid email format, expected format: user@example.com"));
    }

    @Test
    public void emailOnFailedWithoutTLD() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("user@example.");
        });

        Assertions.assertTrue(exception.getMessage().contains("Invalid email format, expected format: user@example.com"));
    }

    @Test
    public void emailOnFailedWithoutUsername() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("@example.com");
        });

        Assertions.assertTrue(exception.getMessage().contains("Invalid email format, expected format: user@example.com"));
    }

    @Test
    public void emailOnFailedWithMultipleAtSymbols() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("user@@example.com");
        });

        Assertions.assertTrue(exception.getMessage().contains("Invalid email format, expected format: user@example.com"));
    }

    @Test
    public void emailOnFailedWithSpacesInUsername() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("user name@example.com");
        });

        Assertions.assertTrue(exception.getMessage().contains("Invalid email format, expected format: user@example.com"));
    }

    @Test
    public void emailOnFailedWithSpacesInDomain() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("user@example .com");
        });

        Assertions.assertTrue(exception.getMessage().contains("Invalid email format, expected format: user@example.com"));
    }

    @Test
    public void emailOnFailedWithInvalidCharactersInUsername() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("user#@example.com");
        });

        Assertions.assertTrue(exception.getMessage().contains("Invalid email format, expected format: user@example.com"));
    }

    @Test
    public void emailOnFailedWithTooShortTLD() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("user@example.c");
        });

        Assertions.assertTrue(exception.getMessage().contains("Invalid email format, expected format: user@example.com"));
    }

    @Test
    public void emailOnFailedWithTooLongTLD() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("user@example.toolong12345");
        });

        Assertions.assertTrue(exception.getMessage().contains("Invalid email format, expected format: user@example.com"));
    }

    @Test
    public void emailOnFailedWithTooLongLength() {
        String longEmail = "a".repeat(245) + "@example.com";
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of(longEmail);
        });

        Assertions.assertTrue(exception.getMessage().contains("Email must be between 3 and 255 characters"));
    }

    @Test
    public void emailOnFailedWithTooShortLength() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("a@");
        });

        Assertions.assertTrue(exception.getMessage().contains("Invalid email format, expected format: user@example.com"));
    }

    @Test
    public void emailOnFailedWithEndingDot() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Email.of("user@example.com.");
        });

        Assertions.assertTrue(exception.getMessage().contains("Invalid email format, expected format: user@example.com"));
    }

    @Test
    public void emailOnSuccessWithStartingDot() {
        Email email = Email.of(".user@example.com");
        Assertions.assertEquals(".user@example.com", email.getValue());
    }

    @Test
    public void emailOnSuccessWithConsecutiveDots() {
        Email email = Email.of("user..name@example.com");
        Assertions.assertEquals("user..name@example.com", email.getValue());
    }
}
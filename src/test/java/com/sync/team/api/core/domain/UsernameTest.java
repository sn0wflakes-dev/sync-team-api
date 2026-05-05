package com.sync.team.api.core.domain;

import com.sync.team.api.core.domain.user.Username;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UsernameTest {

    @Test
    public void usernameOnSuccess() {
        Username username = Username.of("john_doe");
        String expectedValue = "john_doe";

        Assertions.assertEquals(expectedValue, username.getValue());
    }

    @Test
    public void usernameOnSuccessWithMinimumLength() {
        Username username = Username.of("abc");
        Assertions.assertEquals("abc", username.getValue());
    }

    @Test
    public void usernameOnSuccessWithMaximumLength() {
        String maxLengthUsername = "a".repeat(30);
        Username username = Username.of(maxLengthUsername);
        Assertions.assertEquals(maxLengthUsername, username.getValue());
    }

    @Test
    public void usernameOnSuccessWithNumbersAndUnderscores() {
        Username username = Username.of("user123_456");
        Assertions.assertEquals("user123_456", username.getValue());
    }

    @Test
    public void usernameOnSuccessWithHyphens() {
        Username username = Username.of("user-name-123");
        Assertions.assertEquals("user-name-123", username.getValue());
    }

    @Test
    public void usernameOnSuccessWithTrimmingWhitespace() {
        Username username = Username.of("  username  ");
        Assertions.assertEquals("username", username.getValue());
    }

    @Test
    public void usernameOnSuccessWithUppercaseLetters() {
        Username username = Username.of("USERNAME");
        Assertions.assertEquals("USERNAME", username.getValue());
    }

    @Test
    public void usernameOnSuccessWithMixedCase() {
        Username username = Username.of("UserName123");
        Assertions.assertEquals("UserName123", username.getValue());
    }

    @Test
    public void usernameOnFailedWithNullValue() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Username.of(null);
        });

        Assertions.assertTrue(exception.getMessage().contains("Username can't be null or empty"));
    }

    @Test
    public void usernameOnFailedWithEmptyString() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Username.of("");
        });

        Assertions.assertTrue(exception.getMessage().contains("Username can't be null or empty"));
    }

    @Test
    public void usernameOnFailedWithBlankString() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Username.of("   ");
        });

        Assertions.assertTrue(exception.getMessage().contains("Username can't be null or empty"));
    }

    @Test
    public void usernameOnFailedWithTooShortLength() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Username.of("ab");
        });

        Assertions.assertTrue(exception.getMessage().contains("Username must be between 3 and 30 characters"));
    }

    @Test
    public void usernameOnFailedWithTooLongLength() {
        String longUsername = "a".repeat(31);
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Username.of(longUsername);
        });

        Assertions.assertTrue(exception.getMessage().contains("Username must be between 3 and 30 characters"));
    }

    @Test
    public void usernameOnFailedWithSpaces() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Username.of("user name");
        });

        Assertions.assertTrue(exception.getMessage().contains("Username may only contain letters, numbers, hyphens (-), and underscores (_)"));
    }

    @Test
    public void usernameOnFailedWithSpecialCharacters() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Username.of("user@name");
        });

        Assertions.assertTrue(exception.getMessage().contains("Username may only contain letters, numbers, hyphens (-), and underscores (_)"));
    }

    @Test
    public void usernameOnFailedWithDots() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Username.of("user.name");
        });

        Assertions.assertTrue(exception.getMessage().contains("Username may only contain letters, numbers, hyphens (-), and underscores (_)"));
    }

    @Test
    public void usernameOnFailedWithMultipleInvalidCharacters() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Username.of("user@#$%name");
        });

        Assertions.assertTrue(exception.getMessage().contains("Username may only contain letters, numbers, hyphens (-), and underscores (_)"));
    }

    @Test
    public void usernameOnFailedWithUnicodeCharacters() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Username.of("usernäme");
        });

        Assertions.assertTrue(exception.getMessage().contains("Username may only contain letters, numbers, hyphens (-), and underscores (_)"));
    }
}
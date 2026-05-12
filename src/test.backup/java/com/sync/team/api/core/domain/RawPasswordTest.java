package com.sync.team.api.core.domain;

import com.sync.team.api.core.domain.user.RawPassword;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class RawPasswordTest {

    @Test
    public void rawPasswordOnSuccess() {
        RawPassword password = RawPassword.of("MySecurePassword123!");
        String expectedValue = "MySecurePassword123!";

        Assertions.assertEquals(expectedValue, password.getValue());
    }

    @Test
    public void rawPasswordOnSuccessWithMinimumLength() {
        RawPassword password = RawPassword.of("Abcdefgh12345678!");
        Assertions.assertEquals("Abcdefgh12345678!", password.getValue());
    }

    @Test
    public void rawPasswordOnSuccessWithMaximumLength() {
        String maxPassword = "A1!" + "a".repeat(61);
        RawPassword password = RawPassword.of(maxPassword);
        Assertions.assertEquals(maxPassword, password.getValue());
    }

    @Test
    public void rawPasswordOnSuccessWithAllSpecialCharacters() {
        RawPassword password = RawPassword.of("Password123!@#$%^&*()");
        Assertions.assertEquals("Password123!@#$%^&*()", password.getValue());
    }

    @Test
    public void rawPasswordOnSuccessWithMoreSpecialCharacters() {
        RawPassword password = RawPassword.of("Test123~`\"$;%'.<>-?+}_|=:");
        Assertions.assertEquals("Test123~`\"$;%'.<>-?+}_|=:", password.getValue());
    }

    @Test
    public void rawPasswordOnSuccessWithTrimmingWhitespace() {
        RawPassword password = RawPassword.of("  MySecurePassword123!  ");
        Assertions.assertEquals("MySecurePassword123!", password.getValue());
    }

    @Test
    public void rawPasswordOnSuccessWithUnderscores() {
        RawPassword password = RawPassword.of("My_Secure_Password123!");
        Assertions.assertEquals("My_Secure_Password123!", password.getValue());
    }

    @Test
    public void rawPasswordOnSuccessWithNumbers() {
        RawPassword password = RawPassword.of("Password1234567890!");
        Assertions.assertEquals("Password1234567890!", password.getValue());
    }

    @Test
    public void rawPasswordOnFailedWithNullValue() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of(null);
        });

        Assertions.assertTrue(exception.getMessage().contains("Password can't be null or empty"));
    }

    @Test
    public void rawPasswordOnFailedWithEmptyString() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of("");
        });

        Assertions.assertTrue(exception.getMessage().contains("Password can't be null or empty"));
    }

    @Test
    public void rawPasswordOnFailedWithBlankString() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of("   ");
        });

        Assertions.assertTrue(exception.getMessage().contains("Password can't be null or empty"));
    }

    @Test
    public void rawPasswordOnFailedWithTooShort() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of("Short1!");
        });

        Assertions.assertTrue(exception.getMessage().contains("Password must be between 16 and 64 characters long"));
    }

    @Test
    public void rawPasswordOnFailedWithTooLong() {
        String longPassword = "A1!" + "a".repeat(62);
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of(longPassword);
        });

        Assertions.assertTrue(exception.getMessage().contains("Password must be between 16 and 64 characters long"));
    }

    @Test
    public void rawPasswordOnFailedWithoutLowercase() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of("PASSWORD123!@#$%");
        });

        Assertions.assertTrue(exception.getMessage().contains("Password must contain at least one lowercase letter, one uppercase letter, one digit, and one special character"));
    }

    @Test
    public void rawPasswordOnFailedWithoutUppercase() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of("password123!@#$%");
        });

        Assertions.assertTrue(exception.getMessage().contains("Password must contain at least one lowercase letter, one uppercase letter, one digit, and one special character"));
    }

    @Test
    public void rawPasswordOnFailedWithoutDigit() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of("PasswordWithoutNumber!");
        });

        Assertions.assertTrue(exception.getMessage().contains("Password must contain at least one lowercase letter, one uppercase letter, one digit, and one special character"));
    }

    @Test
    public void rawPasswordOnFailedWithoutSpecialCharacter() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of("PasswordWithoutSpecial123");
        });

        Assertions.assertTrue(exception.getMessage().contains("Password must contain at least one lowercase letter, one uppercase letter, one digit, and one special character"));
    }

    @Test
    public void rawPasswordOnFailedWithOnlyLetters() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of("OnlyLettersPassword");
        });

        Assertions.assertTrue(exception.getMessage().contains("Password must contain at least one lowercase letter, one uppercase letter, one digit, and one special character"));
    }

    @Test
    public void rawPasswordOnFailedWithOnlyNumbers() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of("1234567890123456");
        });

        Assertions.assertTrue(exception.getMessage().contains("Password must contain at least one lowercase letter, one uppercase letter, one digit, and one special character"));
    }

    @Test
    public void rawPasswordOnFailedWithOnlySpecialCharacters() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of("!@#$%^&*()!@#$%^");
        });

        Assertions.assertTrue(exception.getMessage().contains("Password must contain at least one lowercase letter, one uppercase letter, one digit, and one special character"));
    }

    @Test
    public void rawPasswordOnFailedWithInvalidSpecialCharacter() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of("Password123\\InvalidChar");
        });

        Assertions.assertTrue(exception.getMessage().contains("Password must contain at least one lowercase letter, one uppercase letter, one digit, and one special character"));
    }

    @Test
    public void rawPasswordOnFailedWithSpacesInMiddle() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RawPassword.of("Password With Spaces123!");
        });

        Assertions.assertTrue(exception.getMessage().contains("Password can't contain spaces"));
    }
}
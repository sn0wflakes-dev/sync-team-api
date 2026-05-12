package com.sync.team.api.core.domain;

import com.sync.team.api.core.domain.user.Name;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class NameTest {

    @Test
    public void nameOnSuccess() {
        Name name = Name.of("Abdurrahman", "Ali");
        String expectedFirstName = "Abdurrahman";
        String expectedLastName = "Ali";
        String expectedFullName = "Abdurrahman Ali";

        Assertions.assertEquals(expectedFullName, name.getFullName());
        Assertions.assertEquals(expectedFirstName, name.getFirstName());
        Assertions.assertEquals(expectedLastName, name.getLastName());
    }

    @Test
    public void nameOnSuccessWithMinimumLength() {
        Name name = Name.of("A", "B");
        Assertions.assertEquals("A B", name.getFullName());
        Assertions.assertEquals("A", name.getFirstName());
        Assertions.assertEquals("B", name.getLastName());
    }

    @Test
    public void nameOnSuccessWithSpacesInNames() {
        Name name = Name.of("Mary Jane", "Watson Parker");
        Assertions.assertEquals("Mary Jane Watson Parker", name.getFullName());
        Assertions.assertEquals("Mary Jane", name.getFirstName());
        Assertions.assertEquals("Watson Parker", name.getLastName());
    }

    @Test
    public void nameOnSuccessWithTrimmingWhitespace() {
        Name name = Name.of("  John  ", "  Doe  ");
        Assertions.assertEquals("John Doe", name.getFullName());
        Assertions.assertEquals("John", name.getFirstName());
        Assertions.assertEquals("Doe", name.getLastName());
    }

    @Test
    public void nameOnFailedWithNullValueAtFirstName() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Name.of(null, "Ali");
        });

        Assertions.assertTrue(exception.getMessage().contains("First name can't be null or empty"));
    }

    @Test
    public void nameOnFailedWithNullValueAtLastName() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Name.of("John", null);
        });

        Assertions.assertTrue(exception.getMessage().contains("Last name can't be null or empty"));
    }

    @Test
    public void nameOnFailedWithEmptyFirstName() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Name.of("", "Doe");
        });

        Assertions.assertTrue(exception.getMessage().contains("First name can't be null or empty"));
    }

    @Test
    public void nameOnFailedWithEmptyLastName() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Name.of("John", "");
        });

        Assertions.assertTrue(exception.getMessage().contains("Last name can't be null or empty"));
    }

    @Test
    public void nameOnFailedWithBlankFirstName() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Name.of("   ", "Doe");
        });

        Assertions.assertTrue(exception.getMessage().contains("First name can't be null or empty"));
    }

    @Test
    public void nameOnFailedWithBlankLastName() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Name.of("John", "   ");
        });

        Assertions.assertTrue(exception.getMessage().contains("Last name can't be null or empty"));
    }

    @Test
    public void nameOnFailedWithNumbersInFirstName() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Name.of("John123", "Doe");
        });

        Assertions.assertTrue(exception.getMessage().contains("Name may only contain letters, and spaces"));
    }

    @Test
    public void nameOnFailedWithNumbersInLastName() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Name.of("John", "Doe456");
        });

        Assertions.assertTrue(exception.getMessage().contains("Name may only contain letters, and spaces"));
    }

    @Test
    public void nameOnFailedWithSpecialCharactersInFirstName() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Name.of("John@#", "Doe");
        });

        Assertions.assertTrue(exception.getMessage().contains("Name may only contain letters, and spaces"));
    }

    @Test
    public void nameOnFailedWithSpecialCharactersInLastName() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Name.of("John", "Doe$%");
        });

        Assertions.assertTrue(exception.getMessage().contains("Name may only contain letters, and spaces"));
    }

    @Test
    public void nameOnFailedWithTooLongName() {
        String longFirstName = "A".repeat(250);
        String longLastName = "B".repeat(10);
        
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Name.of(longFirstName, longLastName);
        });

        Assertions.assertTrue(exception.getMessage().contains("Full name must be between 3 and 255 characters"));
    }

    @Test
    public void nameOnFailedWithTooShortName() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Name.of("A", "");
        });

        Assertions.assertTrue(exception.getMessage().contains("Last name can't be null or empty"));
    }
}

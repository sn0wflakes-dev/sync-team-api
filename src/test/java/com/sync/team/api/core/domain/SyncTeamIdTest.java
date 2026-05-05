package com.sync.team.api.core.domain;

import com.sync.team.api.core.domain.user.SyncTeamId;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.UUID;

public class SyncTeamIdTest {

    @Test
    public void syncTeamIdOnSuccessWithStaticValue() {
        String expectedValue = "12345678-1234-1234-1234-123456789abc";
        SyncTeamId syncTeamId = SyncTeamId.of(expectedValue);

        Assertions.assertEquals(expectedValue, syncTeamId.getValue());
    }

    @Test
    public void syncTeamIdOnSuccessWithGeneratedId() {
        SyncTeamId syncTeamId = SyncTeamId.generateId();
        String value = syncTeamId.getValue();

        Assertions.assertNotNull(value);
        Assertions.assertFalse(value.isEmpty());
        Assertions.assertTrue(value.contains("-"));
        Assertions.assertEquals(36, value.length());
    }

    @Test
    public void syncTeamIdOnSuccessWithValidUuid() {
        String validUuid = UUID.randomUUID().toString();
        SyncTeamId syncTeamId = SyncTeamId.of(validUuid);

        Assertions.assertEquals(validUuid, syncTeamId.getValue());
    }

    @Test
    public void syncTeamIdOnSuccessWithUppercaseUuid() {
        String uppercaseUuid = "12345678-ABCD-1234-EFGH-123456789ABC";
        SyncTeamId syncTeamId = SyncTeamId.of(uppercaseUuid);

        Assertions.assertEquals(uppercaseUuid, syncTeamId.getValue());
    }

    @Test
    public void syncTeamIdOnSuccessWithLowercaseUuid() {
        String lowercaseUuid = "12345678-abcd-1234-efgh-123456789abc";
        SyncTeamId syncTeamId = SyncTeamId.of(lowercaseUuid);

        Assertions.assertEquals(lowercaseUuid, syncTeamId.getValue());
    }

    @Test
    public void syncTeamIdOnSuccessWithMixedCaseUuid() {
        String mixedCaseUuid = "12345678-AbCd-1234-EfGh-123456789aBc";
        SyncTeamId syncTeamId = SyncTeamId.of(mixedCaseUuid);

        Assertions.assertEquals(mixedCaseUuid, syncTeamId.getValue());
    }

    @Test
    public void syncTeamIdOnSuccessWithNonUuidString() {
        String nonUuidValue = "custom-user-id-123";
        SyncTeamId syncTeamId = SyncTeamId.of(nonUuidValue);

        Assertions.assertEquals(nonUuidValue, syncTeamId.getValue());
    }

    @Test
    public void syncTeamIdOnSuccessWithNumericString() {
        String numericId = "123456789";
        SyncTeamId syncTeamId = SyncTeamId.of(numericId);

        Assertions.assertEquals(numericId, syncTeamId.getValue());
    }

    @Test
    public void syncTeamIdOnSuccessWithShortId() {
        String shortId = "abc";
        SyncTeamId syncTeamId = SyncTeamId.of(shortId);

        Assertions.assertEquals(shortId, syncTeamId.getValue());
    }

    @Test
    public void syncTeamIdGenerateIdProducesUniqueValues() {
        SyncTeamId id1 = SyncTeamId.generateId();
        SyncTeamId id2 = SyncTeamId.generateId();

        Assertions.assertNotEquals(id1.getValue(), id2.getValue());
    }

    @Test
    public void syncTeamIdGenerateIdProducesValidUuidFormat() {
        SyncTeamId syncTeamId = SyncTeamId.generateId();
        String value = syncTeamId.getValue();

        Assertions.assertDoesNotThrow(() -> UUID.fromString(value));
    }

    @Test
    public void syncTeamIdOnFailedWithNullValue() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            SyncTeamId.of(null);
        });

        Assertions.assertTrue(exception.getMessage().contains("User id can't be null or empty"));
    }

    @Test
    public void syncTeamIdOnFailedWithEmptyString() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            SyncTeamId.of("");
        });

        Assertions.assertTrue(exception.getMessage().contains("User id can't be null or empty"));
    }

    @Test
    public void syncTeamIdOnFailedWithBlankString() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            SyncTeamId.of("   ");
        });

        Assertions.assertTrue(exception.getMessage().contains("User id can't be null or empty"));
    }

    @Test
    public void syncTeamIdOnFailedWithWhitespaceOnly() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            SyncTeamId.of("\t\n\r");
        });

        Assertions.assertTrue(exception.getMessage().contains("User id can't be null or empty"));
    }

    @Test
    public void syncTeamIdOnFailedWithTabsAndSpaces() {
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            SyncTeamId.of("\t   \n   \r");
        });

        Assertions.assertTrue(exception.getMessage().contains("User id can't be null or empty"));
    }
}
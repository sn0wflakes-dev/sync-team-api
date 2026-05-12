package com.sync.team.api.core.domain;

import com.sync.team.api.core.domain.shared.Timestamp;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class TimestampTest {

    @Test
    public void timestampOnSuccessWithNow() {
        Timestamp timestamp = Timestamp.now();

        Assertions.assertNotNull(timestamp.getCreatedAt());
        Assertions.assertNotNull(timestamp.getUpdatedAt());
        Assertions.assertEquals(timestamp.getCreatedAt(), timestamp.getUpdatedAt());
    }

    @Test
    public void timestampOnSuccessWithSpecificDates() {
        OffsetDateTime createdAt = OffsetDateTime.of(2023, 1, 1, 10, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime updatedAt = OffsetDateTime.of(2023, 1, 2, 15, 30, 0, 0, ZoneOffset.UTC);
        
        Timestamp timestamp = Timestamp.of(createdAt, updatedAt);

        Assertions.assertEquals(createdAt, timestamp.getCreatedAt());
        Assertions.assertEquals(updatedAt, timestamp.getUpdatedAt());
    }

    @Test
    public void timestampOnSuccessWithSameDates() {
        OffsetDateTime sameDate = OffsetDateTime.of(2023, 5, 15, 14, 30, 0, 0, ZoneOffset.UTC);
        
        Timestamp timestamp = Timestamp.of(sameDate, sameDate);

        Assertions.assertEquals(sameDate, timestamp.getCreatedAt());
        Assertions.assertEquals(sameDate, timestamp.getUpdatedAt());
    }

    @Test
    public void timestampOnSuccessWithDifferentTimeZones() {
        OffsetDateTime createdAt = OffsetDateTime.of(2023, 3, 15, 10, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime updatedAt = OffsetDateTime.of(2023, 3, 15, 15, 0, 0, 0, ZoneOffset.of("+05:00"));
        
        Timestamp timestamp = Timestamp.of(createdAt, updatedAt);

        Assertions.assertEquals(createdAt, timestamp.getCreatedAt());
        Assertions.assertEquals(updatedAt, timestamp.getUpdatedAt());
        Assertions.assertNotEquals(createdAt.getOffset(), updatedAt.getOffset());
    }

    @Test
    public void timestampOnSuccessWithUpdatedAtBeforeCreatedAt() {
        OffsetDateTime createdAt = OffsetDateTime.of(2023, 6, 1, 10, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime updatedAt = OffsetDateTime.of(2023, 5, 31, 10, 0, 0, 0, ZoneOffset.UTC);
        
        Timestamp timestamp = Timestamp.of(createdAt, updatedAt);

        Assertions.assertEquals(createdAt, timestamp.getCreatedAt());
        Assertions.assertEquals(updatedAt, timestamp.getUpdatedAt());
        Assertions.assertTrue(updatedAt.isBefore(createdAt));
    }

    @Test
    public void timestampOnSuccessWithNanoseconds() {
        OffsetDateTime createdAt = OffsetDateTime.of(2023, 7, 10, 14, 30, 45, 123456789, ZoneOffset.UTC);
        OffsetDateTime updatedAt = OffsetDateTime.of(2023, 7, 10, 14, 30, 45, 987654321, ZoneOffset.UTC);
        
        Timestamp timestamp = Timestamp.of(createdAt, updatedAt);

        Assertions.assertEquals(createdAt, timestamp.getCreatedAt());
        Assertions.assertEquals(updatedAt, timestamp.getUpdatedAt());
        Assertions.assertEquals(123456789, timestamp.getCreatedAt().getNano());
        Assertions.assertEquals(987654321, timestamp.getUpdatedAt().getNano());
    }

    @Test
    public void timestampOnSuccessWithMaxDateTime() {
        OffsetDateTime maxDateTime = OffsetDateTime.MAX;
        
        Timestamp timestamp = Timestamp.of(maxDateTime, maxDateTime);

        Assertions.assertEquals(maxDateTime, timestamp.getCreatedAt());
        Assertions.assertEquals(maxDateTime, timestamp.getUpdatedAt());
    }

    @Test
    public void timestampOnSuccessWithMinDateTime() {
        OffsetDateTime minDateTime = OffsetDateTime.MIN;
        
        Timestamp timestamp = Timestamp.of(minDateTime, minDateTime);

        Assertions.assertEquals(minDateTime, timestamp.getCreatedAt());
        Assertions.assertEquals(minDateTime, timestamp.getUpdatedAt());
    }

    @Test
    public void timestampOnSuccessWithLeapYear() {
        OffsetDateTime leapYearDate = OffsetDateTime.of(2020, 2, 29, 12, 0, 0, 0, ZoneOffset.UTC);
        
        Timestamp timestamp = Timestamp.of(leapYearDate, leapYearDate);

        Assertions.assertEquals(leapYearDate, timestamp.getCreatedAt());
        Assertions.assertEquals(leapYearDate, timestamp.getUpdatedAt());
    }

    @Test
    public void timestampNowProducesCurrentTime() {
        OffsetDateTime before = OffsetDateTime.now();
        Timestamp timestamp = Timestamp.now();
        OffsetDateTime after = OffsetDateTime.now();

        Assertions.assertFalse(timestamp.getCreatedAt().isBefore(before));
        Assertions.assertFalse(timestamp.getCreatedAt().isAfter(after));
        Assertions.assertFalse(timestamp.getUpdatedAt().isBefore(before));
        Assertions.assertFalse(timestamp.getUpdatedAt().isAfter(after));
    }

    @Test
    public void timestampNowCreatesIdenticalTimestamps() {
        Timestamp timestamp = Timestamp.now();
        
        Assertions.assertEquals(timestamp.getCreatedAt(), timestamp.getUpdatedAt());
    }

    @Test
    public void timestampOfAcceptsNullCreatedAt() {
        OffsetDateTime updatedAt = OffsetDateTime.now();
        
        Timestamp timestamp = Timestamp.of(null, updatedAt);

        Assertions.assertNull(timestamp.getCreatedAt());
        Assertions.assertEquals(updatedAt, timestamp.getUpdatedAt());
    }

    @Test
    public void timestampOfAcceptsNullUpdatedAt() {
        OffsetDateTime createdAt = OffsetDateTime.now();
        
        Timestamp timestamp = Timestamp.of(createdAt, null);

        Assertions.assertEquals(createdAt, timestamp.getCreatedAt());
        Assertions.assertNull(timestamp.getUpdatedAt());
    }

    @Test
    public void timestampOfAcceptsBothNull() {
        Timestamp timestamp = Timestamp.of(null, null);

        Assertions.assertNull(timestamp.getCreatedAt());
        Assertions.assertNull(timestamp.getUpdatedAt());
    }

    @Test
    public void timestampPreservesImmutability() {
        OffsetDateTime originalCreatedAt = OffsetDateTime.of(2023, 8, 1, 10, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime originalUpdatedAt = OffsetDateTime.of(2023, 8, 2, 10, 0, 0, 0, ZoneOffset.UTC);
        
        Timestamp timestamp = Timestamp.of(originalCreatedAt, originalUpdatedAt);
        
        OffsetDateTime retrievedCreatedAt = timestamp.getCreatedAt();
        OffsetDateTime retrievedUpdatedAt = timestamp.getUpdatedAt();

        Assertions.assertEquals(originalCreatedAt, retrievedCreatedAt);
        Assertions.assertEquals(originalUpdatedAt, retrievedUpdatedAt);
        Assertions.assertSame(originalCreatedAt, retrievedCreatedAt);
        Assertions.assertSame(originalUpdatedAt, retrievedUpdatedAt);
    }
}
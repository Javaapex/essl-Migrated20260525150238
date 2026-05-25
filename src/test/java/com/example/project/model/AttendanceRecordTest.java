package com.example.project.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class AttendanceRecordTest {

    private AttendanceRecord record;

    @BeforeEach
    void setUp() {
        record = new AttendanceRecord();
    }

    @Test
    void testSetAndGetUserId() {
        record.setUserId("user123");
        assertEquals("user123", record.getUserId());
    }

    @Test
    void testSetUserIdToNull() {
        record.setUserId("user123");
        record.setUserId(null);
        assertNull(record.getUserId());
    }

    @Test
    void testSetUserIdEmptyString() {
        record.setUserId("");
        assertEquals("", record.getUserId());
    }

    @Test
    void testSetAndGetUserName() {
        record.setUserName("John Doe");
        assertEquals("John Doe", record.getUserName());
    }

    @Test
    void testSetUserNameToNull() {
        record.setUserName("John Doe");
        record.setUserName(null);
        assertNull(record.getUserName());
    }

    @Test
    void testSetUserNameEmptyString() {
        record.setUserName("");
        assertEquals("", record.getUserName());
    }

    @Test
    void testSetAndGetDate() {
        LocalDate date = LocalDate.of(2024, 1, 15);
        record.setDate(date);
        assertEquals(date, record.getDate());
    }

    @Test
    void testSetDateToNull() {
        record.setDate(LocalDate.now());
        record.setDate(null);
        assertNull(record.getDate());
    }

    @Test
    void testSetDateSpecificValue() {
        LocalDate date = LocalDate.of(2023, 12, 31);
        record.setDate(date);
        assertEquals(2023, record.getDate().getYear());
        assertEquals(12, record.getDate().getMonthValue());
        assertEquals(31, record.getDate().getDayOfMonth());
    }

    @Test
    void testSetInTimeUpdatesInTime() {
        LocalDateTime inTime = LocalDateTime.of(2024, 1, 15, 9, 0);
        record.setInTime(inTime);
        assertEquals(inTime, record.getInTime());
    }

    @Test
    void testSetInTimeWithoutOutTimeDoesNotSetDuration() {
        LocalDateTime inTime = LocalDateTime.of(2024, 1, 15, 9, 0);
        record.setInTime(inTime);
        assertNull(record.getDuration());
    }

    @Test
    void testSetInTimeToNull() {
        record.setInTime(null);
        assertNull(record.getInTime());
    }

    @Test
    void testSetOutTimeUpdatesOutTime() {
        LocalDateTime outTime = LocalDateTime.of(2024, 1, 15, 17, 0);
        record.setOutTime(outTime);
        assertEquals(outTime, record.getOutTime());
    }

    @Test
    void testSetOutTimeWithoutInTimeDoesNotSetDuration() {
        LocalDateTime outTime = LocalDateTime.of(2024, 1, 15, 17, 0);
        record.setOutTime(outTime);
        assertNull(record.getDuration());
    }

    @Test
    void testSetOutTimeToNull() {
        record.setOutTime(null);
        assertNull(record.getOutTime());
    }

    @Test
    void testDurationCalculatedWhenBothTimesSet() {
        LocalDateTime inTime = LocalDateTime.of(2024, 1, 15, 9, 0);
        LocalDateTime outTime = LocalDateTime.of(2024, 1, 15, 15, 4);
        record.setInTime(inTime);
        record.setOutTime(outTime);
        assertEquals("6h 4m", record.getDuration());
    }

    @Test
    void testDurationCalculatedExactHours() {
        LocalDateTime inTime = LocalDateTime.of(2024, 1, 15, 8, 0);
        LocalDateTime outTime = LocalDateTime.of(2024, 1, 15, 16, 0);
        record.setInTime(inTime);
        record.setOutTime(outTime);
        assertEquals("8h 0m", record.getDuration());
    }

    @Test
    void testDurationCalculatedZeroHoursWithMinutes() {
        LocalDateTime inTime = LocalDateTime.of(2024, 1, 15, 9, 0);
        LocalDateTime outTime = LocalDateTime.of(2024, 1, 15, 9, 45);
        record.setInTime(inTime);
        record.setOutTime(outTime);
        assertEquals("0h 45m", record.getDuration());
    }

    @Test
    void testDurationCalculatedOneHourOneMinute() {
        LocalDateTime inTime = LocalDateTime.of(2024, 1, 15, 9, 0);
        LocalDateTime outTime = LocalDateTime.of(2024, 1, 15, 10, 1);
        record.setInTime(inTime);
        record.setOutTime(outTime);
        assertEquals("1h 1m", record.getDuration());
    }

    @Test
    void testDurationUpdatedWhenOutTimeSetAfterInTime() {
        LocalDateTime inTime = LocalDateTime.of(2024, 1, 15, 9, 0);
        record.setInTime(inTime);
        assertNull(record.getDuration());

        LocalDateTime outTime = LocalDateTime.of(2024, 1, 15, 15, 30);
        record.setOutTime(
package com.oncoprod.mrp.domain.vo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Date Range Value Object Tests")
class DateRangeTest {

    @Test
    @DisplayName("Should create open-ended date range")
    void shouldCreateOpenEndedRange() {
        var startDate = LocalDate.of(2026, 3, 20);
        var range = DateRange.from(startDate);

        assertThat(range.isOngoing()).isTrue();
        assertThat(range.contains(LocalDate.of(2026, 12, 31))).isTrue();
    }

    @Test
    @DisplayName("Should create closed date range")
    void shouldCreateClosedRange() {
        var start = LocalDate.of(2026, 3, 20);
        var end = LocalDate.of(2026, 3, 22);
        var range = DateRange.between(start, end);

        assertThat(range.isOngoing()).isFalse();
        assertThat(range.contains(LocalDate.of(2026, 3, 21))).isTrue();
        assertThat(range.contains(LocalDate.of(2026, 3, 25))).isFalse();
    }

    @Test
    @DisplayName("Should throw exception when start is after end")
    void shouldThrowExceptionWhenInvalidRange() {
        var start = LocalDate.of(2026, 3, 25);
        var end = LocalDate.of(2026, 3, 20);

        assertThatIllegalArgumentException()
            .isThrownBy(() -> new DateRange(start, end))
            .withMessage("Start date must be before end date");
    }

    @Test
    @DisplayName("Should throw exception when start date is null")
    void shouldThrowExceptionWhenStartNull() {
        assertThatNullPointerException()
            .isThrownBy(() -> new DateRange(null, LocalDate.now()))
            .withMessage("Start date cannot be null");
    }

    @Test
    @DisplayName("Should not contain date before start")
    void shouldNotContainDateBeforeStart() {
        var start = LocalDate.of(2026, 3, 20);
        var range = DateRange.from(start);

        assertThat(range.contains(LocalDate.of(2026, 3, 19))).isFalse();
    }

    @Test
    @DisplayName("Should contain start date itself")
    void shouldContainStartDate() {
        var start = LocalDate.of(2026, 3, 20);
        var range = DateRange.from(start);

        assertThat(range.contains(start)).isTrue();
    }

    @Test
    @DisplayName("Should contain end date itself")
    void shouldContainEndDate() {
        var start = LocalDate.of(2026, 3, 20);
        var end = LocalDate.of(2026, 3, 22);
        var range = DateRange.between(start, end);

        assertThat(range.contains(end)).isTrue();
    }
}

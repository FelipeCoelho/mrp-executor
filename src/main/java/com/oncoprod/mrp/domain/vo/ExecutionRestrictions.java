package com.oncoprod.mrp.domain.vo;

import java.time.DayOfWeek;
import java.time.LocalDate;

public record ExecutionRestrictions(
    boolean suspendOnSaturdays,
    boolean suspendOnSundays,
    boolean suspendOnNationalHolidays
) {
    public static ExecutionRestrictions none() {
        return new ExecutionRestrictions(false, false, false);
    }

    public boolean canExecuteOn(LocalDate date) {
        var dayOfWeek = date.getDayOfWeek();

        if (suspendOnSaturdays && dayOfWeek == DayOfWeek.SATURDAY) {
            return false;
        }

        if (suspendOnSundays && dayOfWeek == DayOfWeek.SUNDAY) {
            return false;
        }

        // TODO: integrar com calendário de feriados nacionais
        return true;
    }
}

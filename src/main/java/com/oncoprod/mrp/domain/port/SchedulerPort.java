package com.oncoprod.mrp.domain.port;

import com.oncoprod.mrp.domain.vo.DateRange;
import com.oncoprod.mrp.domain.vo.ExecutionRestrictions;
import com.oncoprod.mrp.domain.vo.Frequency;

public interface SchedulerPort {
    void schedule(
        String jobId,
        Frequency frequency,
        DateRange dateRange,
        ExecutionRestrictions restrictions
    );

    void cancel(String jobId);
}

package com.oncoprod.mrp.application.command;

import com.oncoprod.mrp.domain.vo.ExecutionRestrictions;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public record ExecuteMrpCommand(
    List<String> distributionCenters,
    Optional<String> materialCategory,
    String frequency,
    LocalDate startExecutionDate,
    Optional<LocalDate> endExecutionDate,
    ExecutionRestrictions restrictions
) {}

package com.oncoprod.mrp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record MrpExecutionRequest(
    @JsonProperty("distributionCenters")
    @NotEmpty(message = "Distribution centers cannot be empty")
    List<String> distributionCenters,

    @JsonProperty("materialCategory")
    String materialCategory,

    @JsonProperty("frequency")
    @NotNull(message = "Frequency cannot be null")
    String frequency,

    @JsonProperty("startExecutionDate")
    @NotNull(message = "Start execution date is required")
    LocalDate startExecutionDate,

    @JsonProperty("endExecutionDate")
    LocalDate endExecutionDate,

    @JsonProperty("executionRestrictions")
    @NotNull(message = "Execution restrictions are required")
    ExecutionRestrictionsDto executionRestrictions
) {}

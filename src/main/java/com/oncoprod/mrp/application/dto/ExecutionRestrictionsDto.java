package com.oncoprod.mrp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ExecutionRestrictionsDto(
    @JsonProperty("suspendOnSaturdays")
    boolean suspendOnSaturdays,

    @JsonProperty("suspendOnSundays")
    boolean suspendOnSundays,

    @JsonProperty("suspendOnNationalHolidays")
    boolean suspendOnNationalHolidays
) {}

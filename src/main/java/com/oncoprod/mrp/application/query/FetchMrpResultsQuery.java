package com.oncoprod.mrp.application.query;

import java.time.LocalDate;
import java.util.Optional;

public record FetchMrpResultsQuery(
    Optional<LocalDate> executionDate,
    Optional<String> materialCode,
    int page,
    int pageSize
) {}

package com.oncoprod.mrp.application.dto;

import java.util.List;

public record PaginatedResponse<T>(
    List<T> data,
    PaginationMetadata pagination
) {}

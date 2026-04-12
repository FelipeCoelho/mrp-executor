package com.oncoprod.mrp.application.dto;

public record PaginationMetadata(
    int currentPage,
    int totalPages,
    long totalRecords,
    int recordsPerPage
) {}

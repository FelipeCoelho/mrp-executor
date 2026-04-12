package com.oncoprod.mrp.application.query;

import com.oncoprod.mrp.application.dto.MrpResultResponse;
import com.oncoprod.mrp.application.dto.PaginatedResponse;
import com.oncoprod.mrp.application.dto.PaginationMetadata;
import com.oncoprod.mrp.application.mapper.MrpResultMapper;
import com.oncoprod.mrp.domain.port.MrpResultPersistence;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class FetchMrpResultsQueryHandler {
    private final MrpResultPersistence resultPersistence;
    private final MrpResultMapper resultMapper;

    public FetchMrpResultsQueryHandler(
        MrpResultPersistence resultPersistence,
        MrpResultMapper resultMapper
    ) {
        this.resultPersistence = resultPersistence;
        this.resultMapper = resultMapper;
    }

    public PaginatedResponse<MrpResultResponse> handle(FetchMrpResultsQuery query) {
        List<MrpResultResponse> data = resultPersistence
            .findPaginated(query.executionDate(), query.materialCode(), query.page(), query.pageSize())
            .stream()
            .map(resultMapper::toResponse)
            .toList();

        long totalRecords = resultPersistence.count(query.executionDate(), query.materialCode());
        int totalPages = (int) Math.ceil((double) totalRecords / query.pageSize());

        var pagination = new PaginationMetadata(
            query.page(),
            totalPages,
            totalRecords,
            query.pageSize()
        );

        return new PaginatedResponse<>(data, pagination);
    }
}

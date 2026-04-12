package com.oncoprod.mrp.adapter.web;

import com.oncoprod.mrp.application.command.ExecuteMrpCommandHandler;
import com.oncoprod.mrp.application.dto.MrpExecutionRequest;
import com.oncoprod.mrp.application.dto.MrpResultResponse;
import com.oncoprod.mrp.application.dto.PaginatedResponse;
import com.oncoprod.mrp.application.mapper.MrpRequestMapper;
import com.oncoprod.mrp.application.query.FetchMrpResultsQuery;
import com.oncoprod.mrp.application.query.FetchMrpResultsQueryHandler;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Path("/v1/mrp")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MrpResource {

    private final ExecuteMrpCommandHandler commandHandler;
    private final FetchMrpResultsQueryHandler queryHandler;
    private final MrpRequestMapper requestMapper;

    @Inject
    public MrpResource(
        ExecuteMrpCommandHandler commandHandler,
        FetchMrpResultsQueryHandler queryHandler,
        MrpRequestMapper requestMapper
    ) {
        this.commandHandler = commandHandler;
        this.queryHandler = queryHandler;
        this.requestMapper = requestMapper;
    }

    @POST
    @Path("/execute")
    public Response executeMrp(@Valid MrpExecutionRequest request) {
        var command = requestMapper.toCommand(request);
        commandHandler.handle(command);

        return Response.accepted()
            .entity(Map.of(
                "message", "MRP execution started",
                "timestamp", LocalDateTime.now().toString()
            ))
            .build();
    }

    @GET
    @Path("/results")
    public Response getMrpResults(
        @QueryParam("executionDate") String executionDate,
        @QueryParam("page") @DefaultValue("1") int page,
        @QueryParam("pageSize") @DefaultValue("100") int pageSize,
        @QueryParam("materialCode") String materialCode
    ) {
        var query = new FetchMrpResultsQuery(
            Optional.ofNullable(executionDate).map(LocalDate::parse),
            Optional.ofNullable(materialCode),
            page,
            pageSize
        );

        PaginatedResponse<MrpResultResponse> result = queryHandler.handle(query);
        return Response.ok(result).build();
    }
}

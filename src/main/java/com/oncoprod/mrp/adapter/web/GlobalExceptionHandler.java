package com.oncoprod.mrp.adapter.web;

import com.oncoprod.mrp.domain.exception.InsufficientDataException;
import com.oncoprod.mrp.domain.exception.InvalidParameterException;
import com.oncoprod.mrp.domain.exception.MrpExecutionException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.LocalDateTime;
import java.util.Map;

@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception exception) {
        if (exception instanceof InvalidParameterException) {
            return error(Response.Status.BAD_REQUEST, exception);
        }
        if (exception instanceof InsufficientDataException) {
            return error(Response.Status.fromStatusCode(422), exception);
        }
        if (exception instanceof MrpExecutionException) {
            return error(Response.Status.INTERNAL_SERVER_ERROR, exception);
        }
        return error(Response.Status.INTERNAL_SERVER_ERROR, exception);
    }

    private Response error(Response.StatusType status, Exception ex) {
        var body = Map.of(
            "error", ex.getClass().getSimpleName(),
            "message", ex.getMessage() != null ? ex.getMessage() : "Unknown error",
            "timestamp", LocalDateTime.now().toString()
        );
        return Response.status(status).entity(body).build();
    }
}

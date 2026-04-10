package com.mrp.executor.application.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

import java.util.List;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class);

    @Override
    public Response toResponse(Exception exception) {
        LOG.error("Erro capturado", exception);

        if (exception instanceof ConstraintViolationException) {
            return handleConstraintViolation((ConstraintViolationException) exception);
        }

        if (exception instanceof IllegalArgumentException || exception instanceof IllegalStateException) {
            return handleBusinessException(exception);
        }

        ErrorResponse error = new ErrorResponse(
            "Erro interno do servidor",
            Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()
        );
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(error).build();
    }

    private Response handleConstraintViolation(ConstraintViolationException exception) {
        List<String> errors = exception.getConstraintViolations().stream()
            .map(ConstraintViolation::getMessage)
            .toList();

        ErrorResponse error = new ErrorResponse(
            "Erro de validação",
            Response.Status.BAD_REQUEST.getStatusCode(),
            errors
        );
        return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
    }

    private Response handleBusinessException(Exception exception) {
        ErrorResponse error = new ErrorResponse(
            exception.getMessage(),
            Response.Status.BAD_REQUEST.getStatusCode()
        );
        return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
    }
}

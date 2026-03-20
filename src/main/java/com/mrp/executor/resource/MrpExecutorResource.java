package com.mrp.executor.resource;

import com.mrp.executor.service.MrpExecutorService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@Path("/api/jobs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MrpExecutorResource {

    @Inject
    MrpExecutorService executorService;

    @GET
    public Response listAll() {
        return Response.ok(executorService.listAll()).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") String id) {
        return executorService.findById(id)
                .map(job -> Response.ok(job).build())
                .orElse(Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("message", "Job not found: " + id))
                        .build());
    }

    @POST
    public Response create(@Valid MrpJob job) {
        MrpJob created = executorService.create(job);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @POST
    @Path("/{id}/execute")
    public Response execute(@PathParam("id") String id) {
        return executorService.execute(id)
                .map(job -> Response.ok(job).build())
                .orElse(Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("message", "Job not found: " + id))
                        .build());
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") String id) {
        boolean deleted = executorService.delete(id);
        if (deleted) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("message", "Job not found: " + id))
                .build();
    }

    @GET
    @Path("/stats")
    public Response stats() {
        return Response.ok(executorService.getStats()).build();
    }
}

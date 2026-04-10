package com.mrp.executor.adapters.web;

import com.mrp.executor.application.job.CreateJobCommand;
import com.mrp.executor.application.job.JobApplicationService;
import com.mrp.executor.application.job.JobResponse;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/v1/jobs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class JobResource {

    private final JobApplicationService service;

    public JobResource(JobApplicationService service) {
        this.service = service;
    }

    @GET
    public Response listAll() {
        List<JobResponse> jobs = service.listAll();
        return Response.ok(jobs).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") String id) {
        return service.findById(id)
            .map(job -> Response.ok(job).build())
            .orElse(Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("message", "Job não encontrado: " + id))
                .build());
    }

    @POST
    public Response create(@Valid CreateJobCommand command) {
        JobResponse created = service.create(command);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @POST
    @Path("/{id}/execute")
    public Response execute(@PathParam("id") String id) {
        return service.execute(id)
            .map(job -> Response.ok(job).build())
            .orElse(Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("message", "Job não encontrado: " + id))
                .build());
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") String id) {
        boolean deleted = service.delete(id);
        if (deleted) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND)
            .entity(Map.of("message", "Job não encontrado: " + id))
            .build();
    }

    @GET
    @Path("/stats")
    public Response stats() {
        Map<String, Long> stats = service.getStats();
        return Response.ok(stats).build();
    }
}

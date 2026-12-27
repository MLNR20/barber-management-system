package com.mycompany.barbermanagement.controller;

import com.mycompany.barbermanagement.entity.Barber;
import com.mycompany.barbermanagement.service.BarberService;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

/**
 * Barber endpoints, served under /resources/barbers.
 *
 * GET    /resources/barbers        view all
 * GET    /resources/barbers/{id}   retrieve one for editing
 * POST   /resources/barbers        add
 * PUT    /resources/barbers/{id}   update
 * DELETE /resources/barbers/{id}   delete
 */
@Path("barbers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BarberController {

    private final BarberService service = new BarberService();

    @GET
    public List<Barber> view() {
        return service.view();
    }

    @GET
    @Path("{id}")
    public Response edit(@PathParam("id") String id) {
        return service.edit(id)
                .map(barber -> Response.ok(barber).build())
                .orElseGet(() -> notFound(id));
    }

    @POST
    public Response add(Barber input, @Context UriInfo uriInfo) {
        String error = validate(input);
        if (error != null) {
            return error(Response.Status.BAD_REQUEST, error);
        }
        Barber saved = service.add(input);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(saved.getId())).build();
        return Response.created(location).entity(saved).build();
    }

    @PUT
    @Path("{id}")
    public Response update(@PathParam("id") String id, Barber input) {
        String error = validate(input);
        if (error != null) {
            return error(Response.Status.BAD_REQUEST, error);
        }
        return service.update(input, id)
                .map(barber -> Response.ok(barber).build())
                .orElseGet(() -> notFound(id));
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") String id) {
        return service.delete(id) ? Response.noContent().build() : notFound(id);
    }

    /** @return what is wrong with the input, or null if it can be saved */
    private static String validate(Barber input) {
        if (input == null || isBlank(input.getFirstName()) || isBlank(input.getLastName())) {
            return "First name and last name are required.";
        }
        if (input.getDateJoined() == null) {
            return "Date joined is required.";
        }
        if (tooLong(input.getFirstName(), 100) || tooLong(input.getLastName(), 100)
                || tooLong(input.getEmail(), 254) || tooLong(input.getPhoneNumber(), 20)) {
            return "One of the fields is too long.";
        }
        return null;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static boolean tooLong(String value, int max) {
        return value != null && value.length() > max;
    }

    private static Response notFound(String id) {
        return error(Response.Status.NOT_FOUND, "Barber " + id + " not found.");
    }

    private static Response error(Response.Status status, String message) {
        return Response.status(status).entity(Collections.singletonMap("error", message)).build();
    }
}

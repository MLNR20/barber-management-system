package com.mycompany.barbermanagement.controller;

import com.mycompany.barbermanagement.entity.Customer;
import com.mycompany.barbermanagement.service.CustomerService;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import javax.persistence.PersistenceException;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

/**
 * CRUD endpoints for customers (ids are GUIDs), served under /resources/customers.
 *
 * GET    /resources/customers[?search=text]   list (optionally filtered by name)
 * GET    /resources/customers/{id}            read one
 * POST   /resources/customers                 create
 * PUT    /resources/customers/{id}            update
 * DELETE /resources/customers/{id}            delete
 */
@Path("customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerController {

    private final CustomerService service = new CustomerService();

    @GET
    public List<Customer> list(@QueryParam("search") String search) {
        if (search != null && !search.trim().isEmpty()) {
            return service.search(search.trim());
        }
        return service.view();
    }

    @GET
    @Path("{id}")
    public Response get(@PathParam("id") String id) {
        return service.edit(id)
                .map(customer -> Response.ok(customer).build())
                .orElseGet(() -> notFound(id));
    }

    @POST
    public Response create(Customer input, @Context UriInfo uriInfo) {
        Response invalid = validate(input, null);
        if (invalid != null) {
            return invalid;
        }
        try {
            Customer saved = service.add(input);
            URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(saved.getId())).build();
            return Response.created(location).entity(saved).build();
        } catch (PersistenceException e) {
            return duplicate();
        }
    }

    @PUT
    @Path("{id}")
    public Response update(@PathParam("id") String id, Customer input) {
        if (!service.edit(id).isPresent()) {
            return notFound(id);
        }
        Response invalid = validate(input, id);
        if (invalid != null) {
            return invalid;
        }
        try {
            return service.update(input, id)
                    .map(customer -> Response.ok(customer).build())
                    .orElseGet(() -> notFound(id));
        } catch (PersistenceException e) {
            return duplicate();
        }
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") String id) {
        return service.delete(id) ? Response.noContent().build() : notFound(id);
    }

    /** @return an error response if the input cannot be saved, otherwise null */
    private Response validate(Customer input, String id) {
        if (input == null || isBlank(input.getFirstName()) || isBlank(input.getLastName())
                || isBlank(input.getEmail())) {
            return error(Response.Status.BAD_REQUEST, "First name, last name and email are required.");
        }
        if (tooLong(input.getFirstName(), 100) || tooLong(input.getLastName(), 100)
                || tooLong(input.getEmail(), 254) || tooLong(input.getPhoneNumber(), 20)) {
            return error(Response.Status.BAD_REQUEST, "One of the fields is too long.");
        }
        if (service.emailTaken(input.getEmail(), id)) {
            return error(Response.Status.CONFLICT, "That email address is already used.");
        }
        if (service.phoneTaken(input.getPhoneNumber(), id)) {
            return error(Response.Status.CONFLICT, "That phone number is already used.");
        }
        return null;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static boolean tooLong(String value, int max) {
        return value != null && value.trim().length() > max;
    }

    /** The database unique keys catch two requests saving the same value at once. */
    private static Response duplicate() {
        return error(Response.Status.CONFLICT, "That email address or phone number is already used.");
    }

    private static Response notFound(String id) {
        return error(Response.Status.NOT_FOUND, "Customer " + id + " not found.");
    }

    private static Response error(Response.Status status, String message) {
        return Response.status(status).entity(Collections.singletonMap("error", message)).build();
    }
}

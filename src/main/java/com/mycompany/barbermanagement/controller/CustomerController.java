package com.mycompany.barbermanagement.controller;

import com.mycompany.barbermanagement.entity.Customer;
import com.mycompany.barbermanagement.repository.CustomerRepository;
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
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

/**
 * CRUD endpoints for customers, served under /resources/customers.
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

    private static final int NAME_MAX = 100;
    private static final int PHONE_MAX = 20;

    private final CustomerRepository repository = new CustomerRepository();

    @GET
    public List<Customer> list(@QueryParam("search") String search) {
        if (search != null && !search.trim().isEmpty()) {
            return repository.findByNameContaining(search.trim());
        }
        return repository.findAll();
    }

    @GET
    @Path("{id}")
    public Response get(@PathParam("id") Long id) {
        return repository.findById(id)
                .map(customer -> Response.ok(customer).build())
                .orElseGet(() -> notFound(id));
    }

    @POST
    public Response create(Customer input, @Context UriInfo uriInfo) {
        Response invalid = validate(input);
        if (invalid != null) {
            return invalid;
        }
        Customer customer = new Customer();
        customer.setName(input.getName().trim());
        customer.setPhone(cleanPhone(input.getPhone()));

        Customer saved = repository.save(customer);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(saved.getId())).build();
        return Response.created(location).entity(saved).build();
    }

    @PUT
    @Path("{id}")
    public Response update(@PathParam("id") Long id, Customer input) {
        Response invalid = validate(input);
        if (invalid != null) {
            return invalid;
        }
        return repository.findById(id)
                .map(existing -> {
                    existing.setName(input.getName().trim());
                    existing.setPhone(cleanPhone(input.getPhone()));
                    return Response.ok(repository.update(existing)).build();
                })
                .orElseGet(() -> notFound(id));
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") Long id) {
        return repository.deleteById(id) ? Response.noContent().build() : notFound(id);
    }

    /** @return an error response if the input is invalid, otherwise null */
    private Response validate(Customer input) {
        if (input == null || input.getName() == null || input.getName().trim().isEmpty()) {
            return badRequest("Name is required.");
        }
        if (input.getName().trim().length() > NAME_MAX) {
            return badRequest("Name must be at most " + NAME_MAX + " characters.");
        }
        if (input.getPhone() != null && input.getPhone().trim().length() > PHONE_MAX) {
            return badRequest("Phone must be at most " + PHONE_MAX + " characters.");
        }
        return null;
    }

    private static String cleanPhone(String phone) {
        return phone == null || phone.trim().isEmpty() ? null : phone.trim();
    }

    private static Response badRequest(String message) {
        return Response.status(Response.Status.BAD_REQUEST).entity(Collections.singletonMap("error", message)).build();
    }

    private static Response notFound(Long id) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(Collections.singletonMap("error", "Customer " + id + " not found.")).build();
    }
}

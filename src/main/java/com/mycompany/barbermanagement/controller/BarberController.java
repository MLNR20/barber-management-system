package com.mycompany.barbermanagement.controller;

import com.mycompany.barbermanagement.entity.Barber;
import com.mycompany.barbermanagement.repository.BarberRepository;
import java.util.List;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

/**
 * Barber endpoints, served under /resources/barbers.
 */
@Path("barbers")
@Produces(MediaType.APPLICATION_JSON)
public class BarberController {

    private final BarberRepository repository = new BarberRepository();

    @GET
    public List<Barber> list() {
        return repository.findAll();
    }
}

package com.mycompany.barbermanagement.repository;

import com.mycompany.barbermanagement.entity.Barber;
import java.util.UUID;

public class BarberRepository extends GenericRepository<Barber, UUID> {

    public BarberRepository() {
        super(Barber.class);
    }
}

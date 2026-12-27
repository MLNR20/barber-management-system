package com.mycompany.barbermanagement.repository;

import com.mycompany.barbermanagement.entity.Barber;

public class BarberRepository extends GenericRepository<Barber, Long> {

    public BarberRepository() {
        super(Barber.class);
    }
}

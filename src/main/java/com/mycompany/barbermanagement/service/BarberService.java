package com.mycompany.barbermanagement.service;

import com.mycompany.barbermanagement.entity.Barber;
import com.mycompany.barbermanagement.repository.BarberRepository;

public class BarberService extends GenericService<Barber> {

    public BarberService() {
        super(new BarberRepository());
    }
}

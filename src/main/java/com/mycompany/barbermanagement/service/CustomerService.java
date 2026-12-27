package com.mycompany.barbermanagement.service;

import com.mycompany.barbermanagement.entity.Customer;
import com.mycompany.barbermanagement.repository.CustomerRepository;
import java.util.List;
import java.util.Optional;

public class CustomerService extends GenericService<Customer> {

    private final CustomerRepository customers;

    public CustomerService() {
        this(new CustomerRepository());
    }

    private CustomerService(CustomerRepository customers) {
        super(customers);
        this.customers = customers;
    }

    @Override
    public Customer add(Customer model) {
        clean(model);
        return super.add(model);
    }

    /** Keeps the creation date, and the active flag when the request leaves it out. */
    @Override
    public Optional<Customer> update(Customer model, String id) {
        clean(model);
        return edit(id).flatMap(existing -> {
            model.setDateCreated(existing.getDateCreated());
            if (model.getActive() == null) {
                model.setActive(existing.getActive());
            }
            return super.update(model, id);
        });
    }

    public List<Customer> search(String name) {
        return customers.findByNameContaining(name);
    }

    /** @return true if a customer other than the one with this id already uses the email */
    public boolean emailTaken(String email, String id) {
        String value = cleanEmail(email);
        return value != null && customers.findByEmail(value).stream()
                .anyMatch(c -> !c.getId().toString().equalsIgnoreCase(id));
    }

    public boolean phoneTaken(String phoneNumber, String id) {
        String value = trimToNull(phoneNumber);
        return value != null && customers.findByPhoneNumber(value).stream()
                .anyMatch(c -> !c.getId().toString().equalsIgnoreCase(id));
    }

    private static void clean(Customer model) {
        model.setFirstName(trimToNull(model.getFirstName()));
        model.setLastName(trimToNull(model.getLastName()));
        model.setEmail(cleanEmail(model.getEmail()));
        model.setPhoneNumber(trimToNull(model.getPhoneNumber()));
    }

    /** Lower case, so the unique key also catches the same address typed differently. */
    private static String cleanEmail(String email) {
        String value = trimToNull(email);
        return value == null ? null : value.toLowerCase();
    }

    private static String trimToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}

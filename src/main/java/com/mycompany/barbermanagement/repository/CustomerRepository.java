package com.mycompany.barbermanagement.repository;

import com.mycompany.barbermanagement.entity.Customer;
import java.util.List;
import java.util.UUID;

/**
 * Customer-specific repository. Inherits save, update, findById, findAll, count and deleteById.
 */
public class CustomerRepository extends GenericRepository<Customer, UUID> {

    public CustomerRepository() {
        super(Customer.class);
    }

    public List<Customer> findByNameContaining(String text) {
        return read(em -> em.createQuery(
                        "SELECT c FROM Customer c WHERE LOWER(CONCAT(c.firstName, ' ', c.lastName)) LIKE :text "
                        + "ORDER BY c.firstName, c.lastName", Customer.class)
                .setParameter("text", "%" + text.toLowerCase() + "%")
                .getResultList());
    }

    public List<Customer> findByEmail(String email) {
        return read(em -> em.createQuery("SELECT c FROM Customer c WHERE c.email = :email", Customer.class)
                .setParameter("email", email)
                .getResultList());
    }

    public List<Customer> findByPhoneNumber(String phoneNumber) {
        return read(em -> em.createQuery("SELECT c FROM Customer c WHERE c.phoneNumber = :phone", Customer.class)
                .setParameter("phone", phoneNumber)
                .getResultList());
    }
}

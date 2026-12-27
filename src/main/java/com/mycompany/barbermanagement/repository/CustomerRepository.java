package com.mycompany.barbermanagement.repository;

import com.mycompany.barbermanagement.entity.Customer;
import java.util.List;

/**
 * Customer-specific repository. Inherits save, update, findById, findAll, count and deleteById.
 */
public class CustomerRepository extends GenericRepository<Customer, Long> {

    public CustomerRepository() {
        super(Customer.class);
    }

    public List<Customer> findByNameContaining(String text) {
        return read(em -> em.createQuery(
                        "SELECT c FROM Customer c WHERE LOWER(c.name) LIKE :text ORDER BY c.name", Customer.class)
                .setParameter("text", "%" + text.toLowerCase() + "%")
                .getResultList());
    }
}

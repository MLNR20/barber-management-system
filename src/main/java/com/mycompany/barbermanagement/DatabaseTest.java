package com.mycompany.barbermanagement;

import com.mycompany.barbermanagement.entity.Customer;
import javax.persistence.EntityManager;

/**
 * Run this file (Shift+F6) to check the database connection, the migration and saving a row.
 */
public class DatabaseTest {

    public static void main(String[] args) {
        EntityManager em = JPAUtil.em();
        try {
            Customer c = new Customer();
            c.setFirstName("Test");
            c.setLastName("Client");
            // Email and phone must be unique, so vary them on every run
            long stamp = System.currentTimeMillis();
            c.setEmail("test" + stamp + "@example.com");
            c.setPhoneNumber(String.valueOf(stamp));

            em.getTransaction().begin();
            em.persist(c);
            em.getTransaction().commit();

            System.out.println("Saved customer with id " + c.getId());
            System.out.println("Total customers: "
                    + em.createQuery("SELECT COUNT(c) FROM Customer c", Long.class).getSingleResult());
        } finally {
            em.close();
            JPAUtil.close();
        }
    }
}

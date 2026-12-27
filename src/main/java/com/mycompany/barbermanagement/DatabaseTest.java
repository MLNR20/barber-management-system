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
            c.setName("Test Client");
            c.setPhone("09171234567");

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

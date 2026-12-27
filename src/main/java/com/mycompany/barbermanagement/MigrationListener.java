package com.mycompany.barbermanagement;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Runs the database migrations when the web app starts and closes JPA when it stops.
 */
@WebListener
public class MigrationListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        JPAUtil.init();
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        JPAUtil.close();
    }
}

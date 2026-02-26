package se.baummann.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static SessionFactory sessionFactory;

    static {
        try {
            sessionFactory = new Configuration().configure().buildSessionFactory();

        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);

        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;

    }

    public static void closeSessionFactory() {
        if (sessionFactory != null) {
            sessionFactory.close();

        }
    }
}
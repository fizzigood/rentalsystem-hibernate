package se.baummann.repo;

import se.baummann.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

// One abstract class to rule them all - all repositories will extend this class and get access to the CRUD-operations.
// This class contains all hibernate-code in one place and implements CRUD-operations from the interface.
// The constructor takes the class of the entity as a parameter.
public abstract class AbstractRepository<T, ID>
        implements CrudRepository<T, ID> {

    // The entity class is stored to be used in the findById and findAll methods.
    private final Class<T> entityClass;

    // The constructor takes the class of the entity as a parameter and assigns it to the entityClass.
    protected AbstractRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    // The save method opens a session,
    // begins a transaction,
    // persists the entity,
    // and commits the transaction.
    // If an exception occurs, it rolls back the transaction.
    @Override
    public void save(T entity) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(entity);
            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;

        }

    }

    // The findById method opens a session and retrieves an entity by its ID using the session.get method.
    @Override
    public Optional<T> findById(ID id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.get(entityClass, id));
        }

    }

    // The findAll method opens a session,
    // retrieves all entities of the given type with a simple HQL query,
    // and returns the result as a list.
    @Override
    public List<T> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from " + entityClass.getSimpleName(),
                    entityClass

            ).getResultList();

        }

    }

    // The update method opens a session,
    // begins a transaction,
    // merges the entity (which updates it in the database),
    // and commits the transaction.
    // If an exception occurs, it rolls back the transaction.
    @Override
    public void update(T entity) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(entity);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;

        }

    }

    // The delete method opens a session,
    // begins a transaction,
    // removes the entity from the database,
    // and commits the transaction.
    // If an exception occurs, it rolls back the transaction.
    @Override
    public void delete(T entity) {
        Transaction tx = null; // Transaction variable outside try/catch so it can be accessed in the catch block for rollback.
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.remove(entity);
            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e; // Throw the exception after rolling back - something went wrong.

        }

    }

}
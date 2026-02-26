package se.baummann.repo;

import se.baummann.entity.Rental;
import se.baummann.util.HibernateUtil;
import org.hibernate.Session;

import java.time.LocalDate;
import java.util.List;

// Repo-class that extends AbstractRepository - getting access to both Crud- and AbstractRepository.
// Repository class for Rental entity, providing CRUD operations and any specific queries related to rentals.
// It extends AbstractRepository, which means it inherits all the basic CRUD operations defined in CrudRepository
// and can also have additional methods specific to Rental if needed.
public class RentalRepository extends AbstractRepository<Rental, Integer> {

    public RentalRepository() {
        super(Rental.class);
    }

    // List all active rentals (where returnedAt is null)
    public List<Rental> findActiveRentals() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Rental r WHERE r.returnedAt IS NULL",
                    Rental.class
            ).getResultList();
        }
    }

    //All rentals made for a specific rental object
    public List<Rental> findByRentalObjectId(int objectId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "FROM Rental r WHERE r.rentalObjectId = :objectId",
                            Rental.class
                    )
                    .setParameter("objectId", objectId)
                    .getResultList();

        }
    }

    // All rentals made by a specific member
    public List<Rental> findByMemberId(int memberId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "FROM Rental r WHERE r.member.id = :memberId",
                            Rental.class
                    )
                    .setParameter("memberId", memberId)
                    .getResultList();

        }

    }

    // All rentals within a specific date range
    public List<Rental> findBetweenDates(LocalDate start, LocalDate end) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "FROM Rental r WHERE r.startDate >= :start AND r.endDate <= :end",
                            Rental.class
                    )
                    .setParameter("start", start)
                    .setParameter("end", end)
                    .getResultList();

        }

    }

}
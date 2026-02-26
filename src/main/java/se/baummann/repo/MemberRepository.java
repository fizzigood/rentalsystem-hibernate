package se.baummann.repo;
//Repo-class that extends AbstractRepository - getting access to both Crud- and AbstractRepository.

import se.baummann.entity.Member;
import se.baummann.util.HibernateUtil;
import org.hibernate.Session;

import java.util.List;

public class MemberRepository extends AbstractRepository<Member, Integer> {

    public MemberRepository() {
        super(Member.class);
    }

    // Sök medlemmar efter namn (firstName eller lastName)
    public List<Member> findByName(String name) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "FROM Member m WHERE m.firstName LIKE :name OR m.lastName LIKE :name",
                            Member.class
                    )
                    .setParameter("name", "%" + name + "%")
                    .getResultList();
        }
    }

    // 🔍 Hämta medlemmar med ett visst membershipType
    public List<Member> findByMembershipType(int membershipTypeId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "FROM Member m WHERE m.membershipType.id = :typeId",
                            Member.class
                    )
                    .setParameter("typeId", membershipTypeId)
                    .getResultList();
        }
    }

}
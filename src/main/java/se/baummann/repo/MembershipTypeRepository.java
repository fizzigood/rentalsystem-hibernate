package se.baummann.repo;
//Repo-class that extends AbstractRepository - getting access to both Crud- and AbstractRepository.

import se.baummann.entity.MembershipType;

// Repository class for MembershipType entity, providing CRUD operations and any specific queries related to membership types.
// It extends AbstractRepository, which means it inherits all the basic CRUD operations defined in CrudRepository,
// and can also have additional methods specific to MembershipType if needed.
public class MembershipTypeRepository
        extends AbstractRepository<MembershipType, Integer> {

    public MembershipTypeRepository() {
        super(MembershipType.class);
    }

}

package se.baummann.repo;

import se.baummann.entity.RentalObject;

// Repository class for RentalObject entity, providing CRUD operations and any specific queries related to rental objects.
// It extends AbstractRepository, which means it inherits all the basic CRUD operations defined in CrudRepository,
// and can also have additional methods specific to RentalObject if needed.
public class RentalObjectRepository extends AbstractRepository<RentalObject, Integer> {

    public RentalObjectRepository() {
        super(RentalObject.class);

    }

}

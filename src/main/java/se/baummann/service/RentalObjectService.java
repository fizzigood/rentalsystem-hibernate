package se.baummann.service;

import se.baummann.entity.RentalObject;
import se.baummann.exception.RentalObjectNotFoundException;
import se.baummann.repo.RentalObjectRepository;
import se.baummann.repo.RentalRepository;

import java.util.List;
import java.util.stream.Collectors;

public class RentalObjectService {

    private final RentalObjectRepository rentalObjectRepository;
    private final RentalRepository rentalRepository;

    public RentalObjectService() {
        this.rentalObjectRepository = new RentalObjectRepository();
        this.rentalRepository = new RentalRepository();
    }

    public RentalObjectService(RentalObjectRepository rentalObjectRepository,
                               RentalRepository rentalRepository) {
        this.rentalObjectRepository = rentalObjectRepository;
        this.rentalRepository = rentalRepository;
    }

    // Get all objects
    public List<RentalObject> getAll() {
        return rentalObjectRepository.findAll();
    }

    // Get objects by category, if category is null or blank, return all
    public List<RentalObject> getByType(String type) {
        if (type == null || type.isBlank()) {
            return getAll();
        }
        return rentalObjectRepository.findAll().stream()
                .filter(o -> o.getObjectCategory().toString().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }

    // Get only available objects (not rented)
    public List<RentalObject> getAvailable() {
        List<Integer> rentedIds = rentalRepository.findActiveRentals()
                .stream()
                .map(r -> r.getRentalObject())
                .toList();

        return rentalObjectRepository.findAll().stream()
                .filter(o -> !rentedIds.contains(o.getId()))
                .collect(Collectors.toList());
    }

    // Get all available objects with category filter
    public List<RentalObject> getAvailableByType(String type) {
        return getAvailable().stream()
                .filter(o -> type == null || type.isBlank() || o.getObjectCategory().toString().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }

    // Add new object
    public void addRentalObject(RentalObject object) {
        if (object == null) throw new IllegalArgumentException("RentalObject får inte vara null");
        rentalObjectRepository.save(object);
    }

    // Get object by id
    public RentalObject getById(int id) {
        return rentalObjectRepository.findById(id)
                .orElseThrow(() -> new RentalObjectNotFoundException("RentalObject med id " + id + " finns inte"));
    }

    // Update existing object
    public void updateRentalObject(RentalObject object) {
        rentalObjectRepository.update(object);
    }

}
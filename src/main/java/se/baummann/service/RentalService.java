package se.baummann.service;

import se.baummann.entity.*;
import se.baummann.exception.InvalidRentalDatesException;
import se.baummann.exception.MissingMemberException;
import se.baummann.exception.RentalAlreadyExistsException;
import se.baummann.repo.*;
import se.baummann.strategy.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

// Service class that contains the business logic for managing rentals, including booking, returning, and listing rentals.
// Calculates rental prices based on membership types and rental duration.
public class RentalService {

    private final RentalRepository rentalRepository;
    private final RentalObjectRepository rentalObjectRepository;

    public RentalService() {
        this.rentalRepository = new RentalRepository();
        this.rentalObjectRepository = new RentalObjectRepository();
    }

    // Book a rental
    public Rental bookRental(Member member, RentalObject rentalObject, LocalDate startDate, LocalDate endDate, BigDecimal totalPrice) {
        if (member == null) {
            throw new MissingMemberException("Medlemmen finns inte");
        }
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new InvalidRentalDatesException("Ogiltiga datum: slutdatum kan inte vara före startdatum");
        }

        // Business rule: object cannot be booked if active rental exists
        boolean alreadyRented = rentalRepository.findActiveRentals().stream()
                .anyMatch(r -> r.getRentalObject() == rentalObject.getId());
        if (alreadyRented) {
            throw new RentalAlreadyExistsException("Hyresobjekt med id " + rentalObject.getId() +
                    " 4r redan uthyrt och kan inte bokas igen.");
        }

        if (totalPrice == null) {
            totalPrice = calculatePrice(member, rentalObject, startDate, endDate);
        }

        Rental rental = new Rental(
                member,
                rentalObject.getId(),
                startDate,
                endDate,
                totalPrice
        );
        rentalRepository.save(rental);
        return rental;
    }

    // Return a rental and recalculate price based on actual return date
    public void returnRental(Rental rental, LocalDate returnedAt) {
        rental.setReturnedAt(returnedAt);

        // Recalculate total price based on actual period
        LocalDate effectiveEnd = returnedAt.isBefore(rental.getEndDate())
                ? returnedAt
                : rental.getEndDate();

        // Load the RentalObject to get price_per_day
        RentalObject rentalObject = rentalObjectRepository.findById(rental.getRentalObject())
                .orElseThrow(() -> new IllegalStateException("RentalObject med id " + rental.getRentalObject() + " finns inte"));

        BigDecimal newTotal = calculatePrice(rental.getMember(), rentalObject, rental.getStartDate(), effectiveEnd);
        rental.setTotalPrice(newTotal);

        rentalRepository.update(rental);
    }

    // List all active rentals
    public List<Rental> getActiveRentals() {
        return rentalRepository.findActiveRentals();
    }

    // List all rental objects
    public List<RentalObject> getAllRentalObjects() {
        return rentalObjectRepository.findAll();

    }

    // List all rentals for a specific member
    public List<Rental> getRentalsByMember(int memberId) {
        return rentalRepository.findByMemberId(memberId);

    }

    // Calculate price based on rental duration and membership discount
    public BigDecimal calculatePrice(Member member, RentalObject obj, LocalDate start, LocalDate end) {
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        BigDecimal basePrice = obj.getPricePerDay().multiply(BigDecimal.valueOf(days));

        if (days > 7) {
            basePrice = basePrice.multiply(BigDecimal.valueOf(0.9));
        }

        PricePolicy policy = getPricePolicy(member.getMembershipType());
        return policy.applyDiscount(basePrice);
    }

    // Choose pricing strategy based on membership discount percentage
    private PricePolicy getPricePolicy(MembershipType membershipType) {
        String type = membershipType.getType();
        BigDecimal discountPercent = membershipType.getDiscountPercent();
        if (discountPercent == null) {
            discountPercent = BigDecimal.ZERO;
        }

        return switch (type) {
            case "Premium" -> new Premium(discountPercent);
            case "Student" -> new Student(discountPercent);
            default -> new Standard();
        };
    }

    // Calculate total rental income
    public BigDecimal getTotalRentalIncome() {
        List<Rental> rentals = rentalRepository.findAll();
        return rentals.stream()
                .map(Rental::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

    }

    // Get a rental by its ID
    public Rental getRentalById(int rentalId) {
        return rentalRepository.findById(rentalId).orElse(null);

    }


}
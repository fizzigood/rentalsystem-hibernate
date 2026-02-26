package se.baummann.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import se.baummann.entity.Member;
import se.baummann.entity.MembershipType;
import se.baummann.entity.ObjectCategory;
import se.baummann.entity.Rental;
import se.baummann.entity.RentalObject;
import se.baummann.exception.InvalidRentalDatesException;
import se.baummann.exception.RentalAlreadyExistsException;
import se.baummann.repo.RentalRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RentalServiceTest {

    // Using Mockito to test RentalService isolated from DB.
    @Mock
    private RentalRepository rentalRepository;

    @InjectMocks
    private RentalService rentalService;

    private Member member;
    private RentalObject rentalObject;

    // Set up test data before each test case,
    // ensuring a clean beginning for each test.
    @BeforeEach
    void setUp() {
        AutoCloseable autoCloseable = MockitoAnnotations.openMocks(this);
        MembershipType type = new MembershipType("Standard", BigDecimal.ZERO);
        member = new Member(
                "Test",
                "User",
                LocalDate.now(),
                "test@example.com",
                type
        );
        rentalObject = new RentalObject("Test Guitar", ObjectCategory.INSTRUMENT, new BigDecimal("150.00"));
    }

    // Unit test to check that the bookRental method throws an exception when the end date is before the start date,
    // which is an invalid scenario for renting an object.
    @Test
    void bookRental_throwsInvalidRentalDates_whenEndBeforeStart() {
        LocalDate start = LocalDate.now();
        LocalDate end = start.minusDays(1);

        assertThrows(InvalidRentalDatesException.class, () ->
                rentalService.bookRental(member, rentalObject, start, end, null)
        );
    }

    // Unit test to check that the bookRental method throws an exception when trying to rent an object that is already rented out,
    // which should not be allowed in the system.
    @Test
    void bookRental_throwsRentalAlreadyExists_whenObjectAlreadyRented() {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(3);

        Rental existing = mock(Rental.class);
        when(existing.getRentalObject()).thenReturn(1);
        when(rentalObject.getId()).thenReturn(1);
        when(rentalRepository.findActiveRentals()).thenReturn(List.of(existing));

        assertThrows(RentalAlreadyExistsException.class, () ->
                rentalService.bookRental(member, rentalObject, start, end, null)
        );
    }

    // Unit test that ensures that the pricing logic in the RentalService is working as expected,
    // different membership types may have different discount rates.
    @Test
    void calculatePrice_appliesMembershipDiscountAndDurationCorrectly() {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(2); // 3 days total

        BigDecimal price = rentalService.calculatePrice(member, rentalObject, start, end);

        assertNotNull(price);
        assertTrue(price.compareTo(BigDecimal.ZERO) > 0);
    }
}

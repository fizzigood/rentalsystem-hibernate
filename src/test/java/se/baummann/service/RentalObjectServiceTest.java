package se.baummann.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import se.baummann.entity.ObjectCategory;
import se.baummann.entity.RentalObject;
import se.baummann.exception.RentalObjectNotFoundException;
import se.baummann.repo.RentalObjectRepository;
import se.baummann.repo.RentalRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RentalObjectServiceTest {

    @Mock
    private RentalObjectRepository rentalObjectRepository;

    @Mock
    private RentalRepository rentalRepository;

    @InjectMocks
    private RentalObjectService rentalObjectService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getByType_filtersByCategory() {
        RentalObject guitar = new RentalObject("Guitar", ObjectCategory.INSTRUMENT, new BigDecimal("100"));
        RentalObject room = new RentalObject("Room", ObjectCategory.REPLOKAL, new BigDecimal("500"));
        when(rentalObjectRepository.findAll()).thenReturn(List.of(guitar, room));

        List<RentalObject> instruments = rentalObjectService.getByType("instrument");

        assertEquals(1, instruments.size());
        assertEquals("Guitar", instruments.get(0).getName());
    }

    @Test
    void getById_throwsWhenNotFound() {
        when(rentalObjectRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RentalObjectNotFoundException.class, () -> rentalObjectService.getById(1));
    }

    @Test
    void addRentalObject_savesToRepository() {
        RentalObject obj = new RentalObject("Mic", ObjectCategory.UTRUSTNING, new BigDecimal("80"));

        rentalObjectService.addRentalObject(obj);

        verify(rentalObjectRepository, times(1)).save(any(RentalObject.class));
    }
}


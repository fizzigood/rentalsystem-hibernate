package se.baummann.exception;

public class RentalObjectNotFoundException extends RuntimeException {
    public RentalObjectNotFoundException(String message) {
        super(message);
    }
}


package se.baummann.exception;

public class RentalAlreadyExistsException extends RuntimeException {

    public RentalAlreadyExistsException(String message) {
        super(message);
    }
}

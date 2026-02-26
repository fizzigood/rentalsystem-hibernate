package se.baummann.exception;

public class MissingMemberException extends RuntimeException {
    public MissingMemberException(String message) {
        super(message);
    }
}


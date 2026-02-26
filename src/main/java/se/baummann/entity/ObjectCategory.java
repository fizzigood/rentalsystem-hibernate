package se.baummann.entity;

public enum ObjectCategory {
    INSTRUMENT("instrument"),
    UTRUSTNING("utrustning"),
    REPLOKAL("replokal");

    private final String dbValue;

    ObjectCategory(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    public String toString() {
        return dbValue;
    }
}

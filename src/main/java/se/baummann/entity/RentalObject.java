package se.baummann.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "rental_objects")
public class RentalObject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "object_id")
    private int id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private ObjectCategory objectCategory;

    @Column(name = "price_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerDay;

    protected RentalObject() {

    }

    public RentalObject(String name, ObjectCategory objectCategory, BigDecimal pricePerDay) {
        this.name = name;
        this.objectCategory = objectCategory;
        this.pricePerDay = pricePerDay;
    }

    // getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ObjectCategory getObjectCategory() {return objectCategory;}

    public BigDecimal getPricePerDay() {
        return pricePerDay;
    }


}
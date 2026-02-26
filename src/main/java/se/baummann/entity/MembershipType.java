package se.baummann.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "membership_types")
public class MembershipType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "membership_type_id")
    private int id;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(name = "discount_percent", precision = 5, scale = 2)
    private BigDecimal discountPercent;

    protected MembershipType() {
        // Hibernate
    }

    // New: id-only constructor for creating references to existing rows
    public MembershipType(int id) {
        this.id = id;
    }

    public MembershipType(String type, BigDecimal discountPercent) {
        this.type = type;
        this.discountPercent = discountPercent;
    }

    // getters & setters

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public void setType(int i) {
        this.type = type;
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }

}
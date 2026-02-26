package se.baummann.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

// A class that implements the PricePolicy-interface
public class Student implements PricePolicy {

    private final BigDecimal discountPercent;

    public Student(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }

    // Applies the student discount to the base price and returns the discounted price, rounded to 2 decimal places.
    @Override
    public BigDecimal applyDiscount(BigDecimal basePrice) {
        BigDecimal discount = basePrice.multiply(discountPercent)
                .divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP);
        return basePrice.subtract(discount).setScale(2, RoundingMode.HALF_UP);

    }

}
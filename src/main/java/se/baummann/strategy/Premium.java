package se.baummann.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

// A class that implements the PricePolicy-interface
public class Premium implements PricePolicy {
    // Holds discount percentage for premium members
    private final BigDecimal discountPercent;

    // Initializes the discount percentage for premium members
    public Premium(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }

    // Applies the discount to the base price and returns the final price for premium members
    @Override
    public BigDecimal applyDiscount(BigDecimal basePrice) {
        BigDecimal discount = basePrice.multiply(discountPercent)
                .divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP);
        return basePrice.subtract(discount).setScale(2, RoundingMode.HALF_UP);
        // Returns the final price after applying the discount, rounded to 2 decimals
    }
}

package se.baummann.strategy;

import java.math.BigDecimal;

// A class that implements the PricePolicy-interface
public class Standard implements PricePolicy {

    // No discount applied for standard members, so the base price is returned as is.
    @Override
    public BigDecimal applyDiscount(BigDecimal basePrice) {
        return basePrice;
    }
}

package se.baummann.strategy;

import java.math.BigDecimal;

// Interface with abstract methods and a base price to be used in implementations
public interface PricePolicy {
    BigDecimal applyDiscount(BigDecimal basePrice);

}

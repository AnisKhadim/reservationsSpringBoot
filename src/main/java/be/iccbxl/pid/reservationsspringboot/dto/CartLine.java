package be.iccbxl.pid.reservationsspringboot.dto;

import java.math.BigDecimal;

import be.iccbxl.pid.reservationsspringboot.model.Representation;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** Une ligne du panier, prête à afficher */
@Getter
@AllArgsConstructor
public class CartLine {
    private final Representation representation;
    private final int places;

    public BigDecimal getTotal() {
        BigDecimal price = representation.getShow().getPrice();

        return price == null ? BigDecimal.ZERO : price.multiply(BigDecimal.valueOf(places));
    }
}
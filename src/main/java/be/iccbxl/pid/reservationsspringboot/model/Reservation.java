package be.iccbxl.pid.reservationsspringboot.model;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/** Un utilisateur réserve un nombre de places pour une représentation */
@Data
@NoArgsConstructor
@Entity
@Table(name="reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    // user et representation restent dans equals() : c'est ce qui distingue deux réservations
    @ManyToOne
    @JoinColumn(name="user_id", nullable=false)
    private User user;

    @ManyToOne
    @JoinColumn(name="representation_id", nullable=false)
    private Representation representation;

    /** Nombre de places réservées */
    private int places;

    /** Commande (vide pour les anciennes réservations) */
    @ManyToOne
    @JoinColumn(name="order_id", nullable=true)
    @EqualsAndHashCode.Exclude
    private CustomerOrder order;

    public Reservation(User user, Representation representation, int places) {
        this.places = places;
        this.setUser(user);
        this.setRepresentation(representation);
    }

    public void setUser(User user) {
        if (this.user == user) {
            return;
        }

        User oldUser = this.user;
        this.user = user;

        if (oldUser != null) {
            oldUser.removeReservation(this);
        }
        if (user != null) {
            user.addReservation(this);
        }
    }

    public void setRepresentation(Representation representation) {
        if (this.representation == representation) {
            return;
        }

        Representation oldRepresentation = this.representation;
        this.representation = representation;

        if (oldRepresentation != null) {
            oldRepresentation.removeReservation(this);
        }
        if (representation != null) {
            representation.addReservation(this);
        }
    }

    public void setOrder(CustomerOrder order) {
        if (this.order == order) {
            return;
        }

        CustomerOrder oldOrder = this.order;
        this.order = order;

        if (oldOrder != null) {
            oldOrder.removeReservation(this);
        }
        if (order != null) {
            order.addReservation(this);
        }
    }

    /** Prix du spectacle × nombre de places */
    public BigDecimal getTotal() {
        BigDecimal price = representation.getShow().getPrice();

        return price == null ? BigDecimal.ZERO : price.multiply(BigDecimal.valueOf(places));
    }

    @Override
    public String toString() {
        return representation + " (" + places + " places)";
    }
}
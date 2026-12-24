package be.iccbxl.pid.reservationsspringboot.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Une commande regroupe les réservations confirmées en même temps */
@Data
@NoArgsConstructor
@Entity
@Table(name="orders")
public class CustomerOrder {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="user_id", nullable=false)
    @EqualsAndHashCode.Exclude
    private User user;

    @Enumerated(EnumType.STRING)
    private DeliveryMethod delivery;

    @Enumerated(EnumType.STRING)
    private PaymentMethod payment;

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING;

    @Setter(AccessLevel.NONE)
    private LocalDateTime createdAt;

    // cascade : enregistrer la commande enregistre aussi ses réservations
    @OneToMany(mappedBy="order", cascade=CascadeType.PERSIST)
    @Setter(AccessLevel.NONE)
    @EqualsAndHashCode.Exclude
    private List<Reservation> reservations = new ArrayList<>();

    public CustomerOrder(User user, DeliveryMethod delivery, PaymentMethod payment) {
        this.user = user;
        this.delivery = delivery;
        this.payment = payment;
    }

    public CustomerOrder addReservation(Reservation reservation) {
        if (!this.reservations.contains(reservation)) {
            this.reservations.add(reservation);
            reservation.setOrder(this);
        }

        return this;
    }

    public CustomerOrder removeReservation(Reservation reservation) {
        if (this.reservations.contains(reservation)) {
            this.reservations.remove(reservation);

            if (reservation.getOrder() == this) {
                reservation.setOrder(null);
            }
        }

        return this;
    }


    public BigDecimal getTotal() {
        return reservations.stream()
                .map(Reservation::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isPayableByQrCode() {
        return payment == PaymentMethod.QR_CODE && status == OrderStatus.PENDING;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Commande n° " + id;
    }
}
package be.iccbxl.pid.reservationsspringboot.model;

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

/** Un siège réservé pour une représentation (ex. : B7) */
@Data
@NoArgsConstructor
@Entity
@Table(name="reservation_seats")
public class ReservationSeat {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="reservation_id", nullable=false)
    @EqualsAndHashCode.Exclude
    private Reservation reservation;

    // Répété ici pour que la base interdise deux fois le même siège à la même représentation
    @ManyToOne
    @JoinColumn(name="representation_id", nullable=false)
    @EqualsAndHashCode.Exclude
    private Representation representation;

    private String seat;

    public ReservationSeat(Reservation reservation, String seat) {
        this.reservation = reservation;
        this.representation = reservation.getRepresentation();
        this.seat = seat;
    }

    @Override
    public String toString() {
        return seat;
    }
}
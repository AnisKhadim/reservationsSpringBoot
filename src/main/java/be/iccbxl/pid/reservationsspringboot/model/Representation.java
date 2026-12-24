package be.iccbxl.pid.reservationsspringboot.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@NoArgsConstructor
@Entity
@Table(name="representations")
public class Representation {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    /** Spectacle joué */
    @ManyToOne
    @JoinColumn(name="show_id", nullable=false)
    @EqualsAndHashCode.Exclude
    private Show show;

    /** Date et heure de la représentation */
    @Column(name="`when`")
    private LocalDateTime when;

    /** Lieu de la représentation (si vide : lieu de création du spectacle) */
    @ManyToOne
    @JoinColumn(name="location_id", nullable=true)
    @EqualsAndHashCode.Exclude
    private Location location;

    @OneToMany(mappedBy="representation")
    @Setter(AccessLevel.NONE)
    @EqualsAndHashCode.Exclude
    private List<Reservation> reservations = new ArrayList<>();

    public Representation(Show show, LocalDateTime when, Location location) {
        this.setShow(show);
        this.when = when;
        this.setLocation(location);
    }

    public void setShow(Show show) {
        if (this.show == show) {
            return;
        }

        Show oldShow = this.show;
        this.show = show;

        if (oldShow != null) {
            oldShow.removeRepresentation(this);
        }
        if (show != null) {
            show.addRepresentation(this);
        }
    }

    public void setLocation(Location location) {
        if (this.location == location) {
            return;
        }

        Location oldLocation = this.location;
        this.location = location;

        if (oldLocation != null) {
            oldLocation.removeRepresentation(this);
        }
        if (location != null) {
            location.addRepresentation(this);
        }
    }

    public Representation addReservation(Reservation reservation) {
        if (!this.reservations.contains(reservation)) {
            this.reservations.add(reservation);
            reservation.setRepresentation(this);
        }

        return this;
    }

    public Representation removeReservation(Reservation reservation) {
        if (this.reservations.contains(reservation)) {
            this.reservations.remove(reservation);

            if (reservation.getRepresentation() == this) {
                reservation.setRepresentation(null);
            }
        }

        return this;
    }

    @Override
    public String toString() {
        return show + " - " + when;
    }
}
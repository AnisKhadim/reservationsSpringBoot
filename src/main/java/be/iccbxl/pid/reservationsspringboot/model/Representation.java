package be.iccbxl.pid.reservationsspringboot.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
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

    @Override
    public String toString() {
        return show + " - " + when;
    }
}
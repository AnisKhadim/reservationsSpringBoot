package be.iccbxl.pid.reservationsspringboot.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.github.slugify.Slugify;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@NoArgsConstructor
@Entity
@Table(name="shows")
public class Show {
    private static final Slugify SLUGIFY = Slugify.builder().build();

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(unique=true)
    @Setter(AccessLevel.NONE)
    private String slug;

    private String title;
    private String description;
    private String posterUrl;

    /** Lieu de création du spectacle (peut être inconnu) */
    @ManyToOne
    @JoinColumn(name="location_id", nullable=true)
    @EqualsAndHashCode.Exclude
    private Location location;

    private boolean bookable;
    private BigDecimal price;

    @Setter(AccessLevel.NONE)
    private LocalDateTime createdAt;

    @Setter(AccessLevel.NONE)
    private LocalDateTime updatedAt;

    public Show(String title, String description, String posterUrl, Location location, boolean bookable, BigDecimal price) {
        this.setTitle(title);
        this.description = description;
        this.posterUrl = posterUrl;
        this.setLocation(location);
        this.bookable = bookable;
        this.price = price;
    }

    public void setTitle(String title) {
        this.title = title;
        this.slug = SLUGIFY.slugify(title);
    }

    public void setLocation(Location location) {
        if (this.location == location) {
            return;
        }

        Location oldLocation = this.location;
        this.location = location;

        if (oldLocation != null) {
            oldLocation.removeShow(this);	// déménager de l'ancien lieu
        }
        if (location != null) {
            location.addShow(this);		// emménager dans le nouveau
        }
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return title;
    }
}
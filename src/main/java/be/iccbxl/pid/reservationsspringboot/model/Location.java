package be.iccbxl.pid.reservationsspringboot.model;

import com.github.slugify.Slugify;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@NoArgsConstructor
@Entity
@Table(name="locations")
public class Location {
    private static final Slugify SLUGIFY = Slugify.builder().build();

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(unique=true)
    @Setter(AccessLevel.NONE)
    private String slug;

    private String designation;
    private String address;

    @ManyToOne
    @JoinColumn(name="locality_id", nullable=false)
    @EqualsAndHashCode.Exclude
    private Locality locality;

    private String website;
    private String phone;

    public Location(String designation, String address, Locality locality, String website, String phone) {
        this.setDesignation(designation);
        this.address = address;
        this.setLocality(locality);
        this.website = website;
        this.phone = phone;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
        this.slug = SLUGIFY.slugify(designation);
    }

    public void setLocality(Locality locality) {
        if (this.locality == locality) {
            return;
        }

        Locality oldLocality = this.locality;
        this.locality = locality;

        if (oldLocality != null) {
            oldLocality.removeLocation(this);	// déménager de l'ancienne localité
        }
        if (locality != null) {
            locality.addLocation(this);		// emménager dans la nouvelle
        }
    }

    @Override
    public String toString() {
        return designation;
    }
}
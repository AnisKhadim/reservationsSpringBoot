package be.iccbxl.pid.reservationsspringboot.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@NoArgsConstructor
@Entity
@Table(name="localities")
public class Locality {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "The postal code must not be empty.")
    @Size(max=6, message = "The postal code must not exceed 6 characters.")
    private String postalCode;

    @NotBlank(message = "The locality must not be empty.")
    @Size(max=60, message = "The locality must not exceed 60 characters.")
    private String locality;

    @OneToMany(targetEntity=Location.class, mappedBy="locality")
    @Setter(AccessLevel.NONE)
    @EqualsAndHashCode.Exclude
    private List<Location> locations = new ArrayList<>();

    public Locality(String postalCode, String locality) {
        this.postalCode = postalCode;
        this.locality = locality;
    }

    public Locality addLocation(Location location) {
        if (!this.locations.contains(location)) {
            this.locations.add(location);
            location.setLocality(this);
        }

        return this;
    }

    public Locality removeLocation(Location location) {
        if (this.locations.contains(location)) {
            this.locations.remove(location);

            if (location.getLocality() == this) {
                location.setLocality(null);
            }
        }

        return this;
    }

    @Override
    public String toString() {
        return postalCode + " " + locality;
    }
}
package be.iccbxl.pid.reservationsspringboot.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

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

    public Locality(String postalCode, String locality) {
        this.postalCode = postalCode;
        this.locality = locality;
    }

    @Override
    public String toString() {
        return postalCode + " " + locality;
    }
}
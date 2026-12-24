package be.iccbxl.pid.reservationsspringboot.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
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
@Table(name="types")
public class Type {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "The type must not be empty.")
    @Size(max=30, message = "The type must not exceed 30 characters.")
    private String type;

    @ManyToMany
    @JoinTable(
            name="artist_type",
            joinColumns=@JoinColumn(name="type_id"),
            inverseJoinColumns=@JoinColumn(name="artist_id"))
    @Setter(AccessLevel.NONE)
    @EqualsAndHashCode.Exclude
    private List<Artist> artists = new ArrayList<>();

    public Type(String type) {
        this.type = type;
    }

    public Type addArtist(Artist artist) {
        if (!this.artists.contains(artist)) {
            this.artists.add(artist);
            artist.addType(this);
        }

        return this;
    }

    public Type removeArtist(Artist artist) {
        if (this.artists.contains(artist)) {
            this.artists.remove(artist);
            artist.removeType(this);
        }

        return this;
    }

    @Override
    public String toString() {
        return type;
    }
}
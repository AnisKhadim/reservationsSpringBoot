package be.iccbxl.pid.reservationsspringboot.api.controller;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import be.iccbxl.pid.reservationsspringboot.model.Artist;
import be.iccbxl.pid.reservationsspringboot.service.ArtistService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ArtistApiController {

    private final ArtistService service;

    public ArtistApiController(ArtistService service) {
        this.service = service;
    }

    // GET : tous les artistes
    @GetMapping("/artists")
    public List<Artist> all() {
        return service.getAllArtists();
    }

    // GET : un artiste
    @GetMapping("/artists/{id}")
    public Artist one(@PathVariable long id) {
        return findOr404(id);
    }

    // POST : ajouter un artiste
    @PostMapping("/admin/artists")
    @ResponseStatus(HttpStatus.CREATED)
    public Artist newArtist(@Valid @RequestBody Artist newArtist) {
        newArtist.setId(null);	// la base choisit l'id, pas le client
        service.addArtist(newArtist);

        return newArtist;
    }

    // PUT : modifier un artiste
    @PutMapping("/admin/artists/{id}")
    public Artist replaceArtist(@Valid @RequestBody Artist newArtist, @PathVariable long id) {
        Artist artist = findOr404(id);

        artist.setFirstname(newArtist.getFirstname());
        artist.setLastname(newArtist.getLastname());
        service.updateArtist(id, artist);

        return artist;
    }

    // DELETE : supprimer un artiste
    @DeleteMapping("/admin/artists/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteArtist(@PathVariable long id) {
        try {
            service.deleteArtist(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet artiste est lié à au moins un type.");
        }
    }

    private Artist findOr404(long id) {
        Artist artist = service.getArtist(id);

        if (artist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Artiste introuvable.");
        }

        return artist;
    }
}
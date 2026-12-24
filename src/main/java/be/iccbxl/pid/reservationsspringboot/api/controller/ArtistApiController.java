package be.iccbxl.pid.reservationsspringboot.api.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import be.iccbxl.pid.reservationsspringboot.api.hateoas.ArtistModelAssembler;
import be.iccbxl.pid.reservationsspringboot.model.Artist;
import be.iccbxl.pid.reservationsspringboot.service.ArtistService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ArtistApiController {

    private final ArtistService service;
    private final ArtistModelAssembler assembler;

    public ArtistApiController(ArtistService service, ArtistModelAssembler assembler) {
        this.service = service;
        this.assembler = assembler;
    }

    // GET : tous les artistes
    @GetMapping("/artists")
    public CollectionModel<EntityModel<Artist>> all() {
        List<EntityModel<Artist>> artists = service.getAllArtists().stream()
                .map(assembler::toModel)
                .toList();

        return CollectionModel.of(artists,
                linkTo(methodOn(ArtistApiController.class).all()).withSelfRel());
    }

    // GET : un artiste
    @GetMapping("/artists/{id}")
    public EntityModel<Artist> one(@PathVariable long id) {
        return assembler.toModel(findOr404(id));
    }

    // POST : ajouter un artiste (201 + adresse du nouvel artiste dans l'en-tête Location)
    @PostMapping("/admin/artists")
    public ResponseEntity<EntityModel<Artist>> newArtist(@Valid @RequestBody Artist newArtist) {
        newArtist.setId(null);	// la base choisit l'id, pas le client
        service.addArtist(newArtist);

        return ResponseEntity
                .created(linkTo(methodOn(ArtistApiController.class).one(newArtist.getId())).toUri())
                .body(assembler.toModel(newArtist));
    }

    // PUT : modifier un artiste
    @PutMapping("/admin/artists/{id}")
    public EntityModel<Artist> replaceArtist(@Valid @RequestBody Artist newArtist, @PathVariable long id) {
        Artist artist = findOr404(id);

        artist.setFirstname(newArtist.getFirstname());
        artist.setLastname(newArtist.getLastname());
        service.updateArtist(id, artist);

        return assembler.toModel(artist);
    }

    // DELETE : supprimer un artiste
    @DeleteMapping("/admin/artists/{id}")
    public ResponseEntity<Void> deleteArtist(@PathVariable long id) {
        try {
            service.deleteArtist(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet artiste est lié à au moins un type.");
        }

        return ResponseEntity.noContent().build();
    }

    private Artist findOr404(long id) {
        Artist artist = service.getArtist(id);

        if (artist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Artiste introuvable.");
        }

        return artist;
    }
}
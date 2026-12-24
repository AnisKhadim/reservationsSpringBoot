package be.iccbxl.pid.reservationsspringboot.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import be.iccbxl.pid.reservationsspringboot.model.OrderStatus;
import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.model.Reservation;
import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.UserRepository;
import be.iccbxl.pid.reservationsspringboot.service.Cart;
import be.iccbxl.pid.reservationsspringboot.service.RepresentationService;
import be.iccbxl.pid.reservationsspringboot.service.ReservationService;

@Controller
public class ReservationController {
    private static final int MAX_PLACES = 10;

    private final ReservationService service;
    private final RepresentationService representationService;
    private final UserRepository userRepository;
    private final Cart cart;

    public ReservationController(ReservationService service, RepresentationService representationService,
                                 UserRepository userRepository, Cart cart) {
        this.service = service;
        this.representationService = representationService;
        this.userRepository = userRepository;
        this.cart = cart;
    }

    // Les réservations de l'utilisateur connecté
    @GetMapping("/reservations")
    public String index(Model model, Principal principal) {
        model.addAttribute("reservations", service.getFromUser(currentUser(principal)));
        model.addAttribute("title", "Mes réservations");

        return "reservation/index";
    }

    @GetMapping("/reservations/{id}")
    public String show(Model model, @PathVariable("id") long id, Principal principal) {
        model.addAttribute("reservation", findOwnOr404(id, principal));
        model.addAttribute("title", "Fiche d'une réservation");

        return "reservation/show";
    }

    // Formulaire : choix du nombre de places
    @GetMapping("/representations/{id}/book")
    public String bookForm(Model model, @PathVariable("id") long id) {
        model.addAttribute("representation", findBookableOr404(id));
        model.addAttribute("maxPlaces", MAX_PLACES);
        model.addAttribute("title", "Réserver");

        return "reservation/book";
    }

    // Ajouter au panier
    @PostMapping("/representations/{id}/book")
    public String book(@PathVariable("id") long id, @RequestParam("places") int places,
                       RedirectAttributes redirAttrs) {
        findBookableOr404(id);

        // Le maximum compte aussi les places déjà dans le panier
        if (places < 1 || places > MAX_PLACES - cart.getPlaces(id)) {
            redirAttrs.addFlashAttribute("errorMessage",
                    "Maximum " + MAX_PLACES + " places par représentation (panier compris).");
            return "redirect:/representations/" + id + "/book";
        }

        cart.add(id, places);

        redirAttrs.addFlashAttribute("successMessage", "Places ajoutées au panier.");
        return "redirect:/cart";
    }

    // Formulaire : modifier le nombre de places
    @GetMapping("/reservations/{id}/edit")
    public String edit(Model model, @PathVariable("id") long id, Principal principal) {
        model.addAttribute("reservation", findEditableOr404(id, principal));
        model.addAttribute("maxPlaces", MAX_PLACES);
        model.addAttribute("title", "Modifier une réservation");

        return "reservation/edit";
    }

    // Enregistrer la modification
    @PutMapping("/reservations/{id}/edit")
    public String update(@PathVariable("id") long id, @RequestParam("places") int places,
                         Principal principal, RedirectAttributes redirAttrs) {
        Reservation reservation = findEditableOr404(id, principal);

        if (places < 1 || places > MAX_PLACES) {
            redirAttrs.addFlashAttribute("errorMessage", "Choisissez entre 1 et " + MAX_PLACES + " places.");
            return "redirect:/reservations/" + id + "/edit";
        }

        reservation.setPlaces(places);
        service.updateReservation(id, reservation);

        redirAttrs.addFlashAttribute("successMessage", "Réservation modifiée avec succès.");
        return "redirect:/reservations/" + id;
    }

    private User currentUser(Principal principal) {
        return userRepository.findByLogin(principal.getName());
    }

    // Chacun ne voit que ses propres réservations
    private Reservation findOwnOr404(long id, Principal principal) {
        Reservation reservation = service.getReservation(id);

        if (reservation == null || !reservation.getUser().getId().equals(currentUser(principal).getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation introuvable.");
        }

        return reservation;
    }

    // Une réservation déjà payée ne peut plus être modifiée
    private Reservation findEditableOr404(long id, Principal principal) {
        Reservation reservation = findOwnOr404(id, principal);

        if (reservation.getOrder() != null && reservation.getOrder().getStatus() == OrderStatus.PAID) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation déjà payée.");
        }

        return reservation;
    }

    private Representation findBookableOr404(long id) {
        Representation representation = representationService.getRepresentation(id);

        if (representation == null || !representation.getShow().isBookable()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Représentation introuvable ou non réservable.");
        }

        return representation;
    }
}
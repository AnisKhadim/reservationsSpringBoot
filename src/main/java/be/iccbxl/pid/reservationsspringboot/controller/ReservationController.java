package be.iccbxl.pid.reservationsspringboot.controller;

import java.security.Principal;
import java.util.List;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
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
import be.iccbxl.pid.reservationsspringboot.service.SeatService;

@Controller
public class ReservationController {
    private static final int MAX_PLACES = 10;

    private final ReservationService service;
    private final RepresentationService representationService;
    private final SeatService seatService;
    private final UserRepository userRepository;
    private final Cart cart;

    public ReservationController(ReservationService service, RepresentationService representationService,
                                 SeatService seatService, UserRepository userRepository, Cart cart) {
        this.service = service;
        this.representationService = representationService;
        this.seatService = seatService;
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

    // Nombre de places choisi : on passe au choix des sièges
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

        return "redirect:/representations/" + id + "/seats?places=" + places;
    }

    // Formulaire : choix des sièges
    @GetMapping("/representations/{id}/seats")
    public String seatsForm(Model model, @PathVariable("id") long id, @RequestParam("places") int places) {
        Representation representation = findBookableOr404(id);

        model.addAttribute("representation", representation);
        model.addAttribute("places", places);
        model.addAttribute("plan", seatService.getPlan());
        model.addAttribute("taken", getUnavailableSeats(representation));
        model.addAttribute("selected", List.of());
        model.addAttribute("title", "Choisir les sièges");

        return "reservation/seats";
    }

    // Ajouter les sièges au panier
    @PostMapping("/representations/{id}/seats")
    public String chooseSeats(@PathVariable("id") long id, @RequestParam("places") int places,
                              @RequestParam(name="seats", required=false) Set<String> seats,
                              RedirectAttributes redirAttrs) {
        Representation representation = findBookableOr404(id);
        String error = null;

        if (places < 1 || places > MAX_PLACES - cart.getPlaces(id)) {
            error = "Maximum " + MAX_PLACES + " places par représentation (panier compris).";
        } else if (seats == null || seats.size() != places || !seatService.exist(seats)) {
            error = "Choisissez exactement " + places + " siège(s).";
        } else if (containsAny(getUnavailableSeats(representation), seats)) {
            error = "Un de ces sièges n'est plus disponible.";
        }

        if (error != null) {
            redirAttrs.addFlashAttribute("errorMessage", error);
            return "redirect:/representations/" + id + "/seats?places=" + places;
        }

        cart.add(id, seats);

        redirAttrs.addFlashAttribute("successMessage", "Places ajoutées au panier.");
        return "redirect:/cart";
    }

    // Formulaire : modifier les sièges
    @GetMapping("/reservations/{id}/edit")
    public String edit(Model model, @PathVariable("id") long id, Principal principal) {
        Reservation reservation = findEditableOr404(id, principal);

        model.addAttribute("reservation", reservation);
        model.addAttribute("maxPlaces", MAX_PLACES);
        model.addAttribute("plan", seatService.getPlan());
        model.addAttribute("taken", getSeatsTakenByOthers(reservation));
        model.addAttribute("selected", reservation.getSeatNames());
        model.addAttribute("title", "Modifier une réservation");

        return "reservation/edit";
    }

    // Enregistrer la modification
    @PutMapping("/reservations/{id}/edit")
    public String update(@PathVariable("id") long id,
                         @RequestParam(name="seats", required=false) Set<String> seats,
                         Principal principal, RedirectAttributes redirAttrs) {
        Reservation reservation = findEditableOr404(id, principal);
        String error = null;

        if (seats == null || seats.size() > MAX_PLACES || !seatService.exist(seats)) {
            error = "Choisissez entre 1 et " + MAX_PLACES + " sièges.";
        } else if (containsAny(getSeatsTakenByOthers(reservation), seats)) {
            error = "Un de ces sièges n'est plus disponible.";
        } else {
            try {
                reservation.chooseSeats(seats);
                service.updateReservation(id, reservation);
            } catch (DataIntegrityViolationException e) {
                error = "Un de ces sièges vient d'être réservé par quelqu'un d'autre.";
            }
        }

        if (error != null) {
            redirAttrs.addFlashAttribute("errorMessage", error);
            return "redirect:/reservations/" + id + "/edit";
        }

        redirAttrs.addFlashAttribute("successMessage", "Réservation modifiée avec succès.");
        return "redirect:/reservations/" + id;
    }

    // Sièges déjà réservés + ceux que l'utilisateur a déjà dans son panier
    private Set<String> getUnavailableSeats(Representation representation) {
        Set<String> unavailable = seatService.getTakenSeats(representation);
        unavailable.addAll(cart.getSeats(representation.getId()));

        return unavailable;
    }

    private Set<String> getSeatsTakenByOthers(Reservation reservation) {
        Set<String> taken = seatService.getTakenSeats(reservation.getRepresentation());
        reservation.getSeatNames().forEach(taken::remove);

        return taken;
    }

    private boolean containsAny(Set<String> taken, Set<String> seats) {
        return seats.stream().anyMatch(taken::contains);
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
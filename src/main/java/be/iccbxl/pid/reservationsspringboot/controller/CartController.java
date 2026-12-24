package be.iccbxl.pid.reservationsspringboot.controller;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import be.iccbxl.pid.reservationsspringboot.dto.CartLine;
import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.model.Reservation;
import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.UserRepository;
import be.iccbxl.pid.reservationsspringboot.service.Cart;
import be.iccbxl.pid.reservationsspringboot.service.RepresentationService;
import be.iccbxl.pid.reservationsspringboot.service.ReservationService;

@Controller
public class CartController {
    private final Cart cart;
    private final RepresentationService representationService;
    private final ReservationService reservationService;
    private final UserRepository userRepository;

    public CartController(Cart cart, RepresentationService representationService,
                          ReservationService reservationService, UserRepository userRepository) {
        this.cart = cart;
        this.representationService = representationService;
        this.reservationService = reservationService;
        this.userRepository = userRepository;
    }

    // Aperçu du panier
    @GetMapping("/cart")
    public String index(Model model) {
        List<CartLine> lines = getLines();
        BigDecimal total = lines.stream()
                .map(CartLine::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("lines", lines);
        model.addAttribute("total", total);
        model.addAttribute("title", "Mon panier");

        return "cart/index";
    }

    // Retirer une représentation du panier
    @DeleteMapping("/cart/{id}")
    public String remove(@PathVariable("id") long id, RedirectAttributes redirAttrs) {
        cart.remove(id);

        redirAttrs.addFlashAttribute("successMessage", "Représentation retirée du panier.");
        return "redirect:/cart";
    }

    // Confirmer : chaque ligne du panier devient une réservation
    @PostMapping("/cart/confirm")
    public String confirm(Principal principal, RedirectAttributes redirAttrs) {
        List<CartLine> lines = getLines();

        if (lines.isEmpty()) {
            redirAttrs.addFlashAttribute("errorMessage", "Votre panier est vide.");
            return "redirect:/cart";
        }

        User user = userRepository.findByLogin(principal.getName());
        List<Reservation> reservations = new ArrayList<>();

        for (CartLine line : lines) {
            reservations.add(new Reservation(user, line.getRepresentation(), line.getPlaces()));
        }

        reservationService.addReservations(reservations);
        cart.clear();

        redirAttrs.addFlashAttribute("successMessage", "Commande confirmée avec succès.");
        return "redirect:/reservations";
    }

    // Transforme le contenu du panier (des id) en lignes affichables
    private List<CartLine> getLines() {
        List<CartLine> lines = new ArrayList<>();

        cart.getItems().forEach((id, places) -> {
            Representation representation = representationService.getRepresentation(id);

            // On ignore ce qui n'est plus réservable
            if (representation != null && representation.getShow().isBookable()) {
                lines.add(new CartLine(representation, places));
            }
        });

        return lines;
    }
}
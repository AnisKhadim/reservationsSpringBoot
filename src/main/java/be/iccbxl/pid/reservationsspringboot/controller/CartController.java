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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import be.iccbxl.pid.reservationsspringboot.dto.CartLine;
import be.iccbxl.pid.reservationsspringboot.model.CustomerOrder;
import be.iccbxl.pid.reservationsspringboot.model.DeliveryMethod;
import be.iccbxl.pid.reservationsspringboot.model.PaymentMethod;
import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.model.Reservation;
import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.UserRepository;
import be.iccbxl.pid.reservationsspringboot.service.Cart;
import be.iccbxl.pid.reservationsspringboot.service.CustomerOrderService;
import be.iccbxl.pid.reservationsspringboot.service.RepresentationService;

@Controller
public class CartController {
    private final Cart cart;
    private final RepresentationService representationService;
    private final CustomerOrderService orderService;
    private final UserRepository userRepository;

    public CartController(Cart cart, RepresentationService representationService,
                          CustomerOrderService orderService, UserRepository userRepository) {
        this.cart = cart;
        this.representationService = representationService;
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    // Aperçu du panier
    @GetMapping("/cart")
    public String index(Model model) {
        List<CartLine> lines = getLines();

        model.addAttribute("lines", lines);
        model.addAttribute("total", getTotal(lines));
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

    // Choix de l'envoi des tickets et du paiement
    @GetMapping("/cart/checkout")
    public String checkout(Model model, RedirectAttributes redirAttrs) {
        List<CartLine> lines = getLines();

        if (lines.isEmpty()) {
            redirAttrs.addFlashAttribute("errorMessage", "Votre panier est vide.");
            return "redirect:/cart";
        }

        model.addAttribute("total", getTotal(lines));
        model.addAttribute("deliveries", DeliveryMethod.values());
        model.addAttribute("payments", PaymentMethod.values());
        model.addAttribute("title", "Finaliser la commande");

        return "cart/checkout";
    }

    // Confirmer : le panier devient une commande, chaque ligne une réservation
    @PostMapping("/cart/confirm")
    public String confirm(@RequestParam("delivery") DeliveryMethod delivery,
                          @RequestParam("payment") PaymentMethod payment,
                          Principal principal, RedirectAttributes redirAttrs) {
        List<CartLine> lines = getLines();

        if (lines.isEmpty()) {
            redirAttrs.addFlashAttribute("errorMessage", "Votre panier est vide.");
            return "redirect:/cart";
        }

        User user = userRepository.findByLogin(principal.getName());
        CustomerOrder order = new CustomerOrder(user, delivery, payment);

        for (CartLine line : lines) {
            order.addReservation(new Reservation(user, line.getRepresentation(), line.getPlaces()));
        }

        orderService.addOrder(order);
        cart.clear();

        redirAttrs.addFlashAttribute("successMessage", "Commande confirmée avec succès.");
        return "redirect:/orders/" + order.getId();
    }

    private BigDecimal getTotal(List<CartLine> lines) {
        return lines.stream()
                .map(CartLine::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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
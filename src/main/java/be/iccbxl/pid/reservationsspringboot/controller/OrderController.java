package be.iccbxl.pid.reservationsspringboot.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import be.iccbxl.pid.reservationsspringboot.model.CustomerOrder;
import be.iccbxl.pid.reservationsspringboot.model.OrderStatus;
import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.UserRepository;
import be.iccbxl.pid.reservationsspringboot.service.CustomerOrderService;
import be.iccbxl.pid.reservationsspringboot.service.QrCodeService;

@Controller
public class OrderController {
    private final CustomerOrderService service;
    private final UserRepository userRepository;
    private final QrCodeService qrCodeService;
    private final String frontendUrl;

    public OrderController(CustomerOrderService service, UserRepository userRepository,
                           QrCodeService qrCodeService,
                           @Value("${spring.application.frontend-url}") String frontendUrl) {
        this.service = service;
        this.userRepository = userRepository;
        this.qrCodeService = qrCodeService;
        this.frontendUrl = frontendUrl;
    }

    // Les commandes de l'utilisateur connecté
    @GetMapping("/orders")
    public String index(Model model, Principal principal) {
        model.addAttribute("orders", service.getFromUser(currentUser(principal)));
        model.addAttribute("title", "Mes commandes");

        return "order/index";
    }

    @GetMapping("/orders/{id}")
    public String show(Model model, @PathVariable("id") long id, Principal principal) {
        model.addAttribute("order", findOwnOr404(id, principal));
        model.addAttribute("title", "Fiche d'une commande");

        return "order/show";
    }

    // L'image du QR code : elle contient l'adresse de la page de paiement
    @GetMapping(value = "/orders/{id}/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    public byte[] qrCode(@PathVariable("id") long id, Principal principal) {
        findPayableOr404(id, principal);

        return qrCodeService.generate(frontendUrl + "/orders/" + id + "/pay");
    }

    // Page de paiement (simulation)
    @GetMapping("/orders/{id}/pay")
    public String payForm(Model model, @PathVariable("id") long id, Principal principal) {
        model.addAttribute("order", findPayableOr404(id, principal));
        model.addAttribute("title", "Paiement");

        return "order/pay";
    }

    // Marquer la commande comme payée (simulation)
    @PostMapping("/orders/{id}/pay")
    public String pay(@PathVariable("id") long id, Principal principal, RedirectAttributes redirAttrs) {
        CustomerOrder order = findPayableOr404(id, principal);

        order.setStatus(OrderStatus.PAID);
        service.updateOrder(id, order);

        redirAttrs.addFlashAttribute("successMessage", "Paiement enregistré avec succès.");
        return "redirect:/orders/" + id;
    }

    private User currentUser(Principal principal) {
        return userRepository.findByLogin(principal.getName());
    }

    // Chacun ne voit que ses propres commandes
    private CustomerOrder findOwnOr404(long id, Principal principal) {
        CustomerOrder order = service.getOrder(id);

        if (order == null || !order.getUser().getId().equals(currentUser(principal).getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable.");
        }

        return order;
    }

    // Seulement les commandes par QR code qui ne sont pas encore payées
    private CustomerOrder findPayableOr404(long id, Principal principal) {
        CustomerOrder order = findOwnOr404(id, principal);

        if (!order.isPayableByQrCode()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun paiement en attente pour cette commande.");
        }

        return order;
    }
}
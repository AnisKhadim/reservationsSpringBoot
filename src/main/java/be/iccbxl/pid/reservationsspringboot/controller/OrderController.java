package be.iccbxl.pid.reservationsspringboot.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import be.iccbxl.pid.reservationsspringboot.model.CustomerOrder;
import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.UserRepository;
import be.iccbxl.pid.reservationsspringboot.service.CustomerOrderService;

@Controller
public class OrderController {
    private final CustomerOrderService service;
    private final UserRepository userRepository;

    public OrderController(CustomerOrderService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    @GetMapping("/orders/{id}")
    public String show(Model model, @PathVariable("id") long id, Principal principal) {
        model.addAttribute("order", findOwnOr404(id, principal));
        model.addAttribute("title", "Fiche d'une commande");

        return "order/show";
    }

    // Chacun ne voit que ses propres commandes
    private CustomerOrder findOwnOr404(long id, Principal principal) {
        CustomerOrder order = service.getOrder(id);
        User user = userRepository.findByLogin(principal.getName());

        if (order == null || !order.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable.");
        }

        return order;
    }
}
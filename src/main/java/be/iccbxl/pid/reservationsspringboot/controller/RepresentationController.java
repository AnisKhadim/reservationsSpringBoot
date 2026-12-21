package be.iccbxl.pid.reservationsspringboot.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.service		<h3>Représentations</h3>
		<ul th:unless="${#lists.isEmpty(show.representations)}">
			<li th:each="representation : ${show.representations}">
				<a th:href="@{/representations/{id}(id=${representation.id})}"
th:text="${#temporals.format(representation.when, 'dd/MM/yyyy HH:mm')}">12/10/2012 13:30</a>
				<span th:if="${representation.location}"
th:text="| - ${representation.location.designation}|"> - Dexia Art Center</span>
			</li>
		</ul>
		<p th:if="${#lists.isEmpty(show.representations)}">Aucune représentation.</p>.RepresentationService;

@Controller
public class RepresentationController {
    @Autowired
    RepresentationService service;

    @GetMapping("/representations")
    public String index(Model model) {
        List<Representation> representations = service.getAllRepresentations();

        model.addAttribute("representations", representations);
        model.addAttribute("title", "Liste des représentations");

        return "representation/index";
    }

    @GetMapping("/representations/{id}")
    public String show(Model model, @PathVariable("id") long id) {
        Representation representation = service.getRepresentation(id);

        model.addAttribute("representation", representation);
        model.addAttribute("title", "Fiche d'une représentation");

        return "representation/show";
    }
}
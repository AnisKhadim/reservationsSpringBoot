package be.iccbxl.pid.reservationsspringboot.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import be.iccbxl.pid.reservationsspringboot.model.Artist;
import be.iccbxl.pid.reservationsspringboot.model.ArtistType;
import be.iccbxl.pid.reservationsspringboot.model.Show;
import be.iccbxl.pid.reservationsspringboot.service.LocationService;
import be.iccbxl.pid.reservationsspringboot.service.ShowService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ShowController {
    private final ShowService service;
    private final LocationService locationService;

    @GetMapping("/shows")
    public String index(@RequestParam(defaultValue = "") String keyword,
                        @RequestParam(required = false) Long location,
                        @RequestParam(required = false) Boolean bookable,
                        @RequestParam(defaultValue = "title") String sort,
                        @RequestParam(defaultValue = "1") int page,
                        Model model) {
        model.addAttribute("shows", service.searchShows(keyword, location, bookable, sort, page));
        model.addAttribute("locations", locationService.getAllLocations());
        model.addAttribute("keyword", keyword);
        model.addAttribute("location", location);
        model.addAttribute("bookable", bookable);
        model.addAttribute("sort", sort);
        model.addAttribute("title", "Catalogue des spectacles");

        return "show/index";
    }

    @GetMapping("/shows/{id}")
    public String show(Model model, @PathVariable("id") long id) {
        Show show = service.getShow(id);

        Map<String, List<Artist>> collaborateurs = new TreeMap<>();

        for (ArtistType at : show.getArtistTypes()) {
            collaborateurs.computeIfAbsent(at.getType().getType(), type -> new ArrayList<>())
                    .add(at.getArtist());
        }

        model.addAttribute("collaborateurs", collaborateurs);
        model.addAttribute("show", show);
        model.addAttribute("title", "Fiche d'un spectacle");

        return "show/show";
    }
}
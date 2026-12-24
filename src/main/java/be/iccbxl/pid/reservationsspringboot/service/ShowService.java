package be.iccbxl.pid.reservationsspringboot.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import be.iccbxl.pid.reservationsspringboot.model.Location;
import be.iccbxl.pid.reservationsspringboot.model.Show;
import be.iccbxl.pid.reservationsspringboot.repository.ShowRepository;

@Service
public class ShowService {
    private static final int PAGE_SIZE = 10;

    private static final Sort BY_TITLE = Sort.by("title");

    private static final Map<String, Sort> SORTS = Map.of(
            "title", BY_TITLE,
            "location", Sort.by("l.designation").and(BY_TITLE),
            "price", Sort.by("price").and(BY_TITLE),
            "bookable", Sort.by("bookable").descending().and(BY_TITLE));

    @Autowired
    private ShowRepository showRepository;

    public List<Show> getAllShows() {
        List<Show> shows = new ArrayList<>();

        showRepository.findAll().forEach(shows::add);

        return shows;
    }

    public Page<Show> searchShows(String keyword, Long locationId, Boolean bookable, String sort, int page) {
        PageRequest pageRequest = PageRequest.of(Math.max(page, 1) - 1, PAGE_SIZE, SORTS.getOrDefault(sort, BY_TITLE));

        return showRepository.search(keyword.trim(), locationId, bookable, pageRequest);
    }

    public Show getShow(long id) {
        return showRepository.findById(id);
    }

    public void addShow(Show show) {
        showRepository.save(show);
    }

    public void updateShow(long id, Show show) {
        showRepository.save(show);
    }

    public void deleteShow(long id) {
        showRepository.deleteById(id);
    }

    public List<Show> getFromLocation(Location location) {
        return showRepository.findByLocation(location);
    }
}
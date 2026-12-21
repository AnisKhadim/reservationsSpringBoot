package be.iccbxl.pid.reservationsspringboot.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import be.iccbxl.pid.reservationsspringboot.model.Location;
import be.iccbxl.pid.reservationsspringboot.model.Show;
import be.iccbxl.pid.reservationsspringboot.repository.ShowRepository;

@Service
public class ShowService {
    @Autowired
    private ShowRepository showRepository;

    public List<Show> getAllShows() {
        List<Show> shows = new ArrayList<>();

        showRepository.findAll().forEach(shows::add);

        return shows;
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
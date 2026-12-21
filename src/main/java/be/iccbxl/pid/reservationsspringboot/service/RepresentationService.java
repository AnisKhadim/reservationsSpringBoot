package be.iccbxl.pid.reservationsspringboot.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import be.iccbxl.pid.reservationsspringboot.model.Location;
import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.model.Show;
import be.iccbxl.pid.reservationsspringboot.repository.RepresentationRepository;

@Service
public class RepresentationService {
    @Autowired
    private RepresentationRepository representationRepository;

    public List<Representation> getAllRepresentations() {
        List<Representation> representations = new ArrayList<>();

        representationRepository.findAll().forEach(representations::add);

        return representations;
    }

    public Representation getRepresentation(long id) {
        return representationRepository.findById(id);
    }

    public void addRepresentation(Representation representation) {
        representationRepository.save(representation);
    }

    public void updateRepresentation(long id, Representation representation) {
        representationRepository.save(representation);
    }

    public void deleteRepresentation(long id) {
        representationRepository.deleteById(id);
    }

    public List<Representation> getFromLocation(Location location) {
        return representationRepository.findByLocation(location);
    }

    public List<Representation> getFromShow(Show show) {
        return representationRepository.findByShow(show);
    }
}
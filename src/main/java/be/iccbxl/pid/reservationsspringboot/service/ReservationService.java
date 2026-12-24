package be.iccbxl.pid.reservationsspringboot.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.model.Reservation;
import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.ReservationRepository;

@Service
public class ReservationService {
    @Autowired
    private ReservationRepository reservationRepository;

    public List<Reservation> getAllReservations() {
        List<Reservation> reservations = new ArrayList<>();

        reservationRepository.findAll().forEach(reservations::add);

        return reservations;
    }

    public Reservation getReservation(long id) {
        return reservationRepository.findById(id);
    }

    public void addReservation(Reservation reservation) {
        reservationRepository.save(reservation);
    }

    public void addReservations(List<Reservation> reservations) {
        reservationRepository.saveAll(reservations);
    }

    public void updateReservation(long id, Reservation reservation) {
        reservationRepository.save(reservation);
    }

    public void deleteReservation(long id) {
        reservationRepository.deleteById(id);
    }

    public List<Reservation> getFromUser(User user) {
        return reservationRepository.findByUser(user);
    }

    public List<Reservation> getFromRepresentation(Representation representation) {
        return reservationRepository.findByRepresentation(representation);
    }
}
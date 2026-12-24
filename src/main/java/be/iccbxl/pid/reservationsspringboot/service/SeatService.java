package be.iccbxl.pid.reservationsspringboot.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.model.ReservationSeat;
import be.iccbxl.pid.reservationsspringboot.repository.ReservationSeatRepository;

/** Plan de salle : le même pour tous les lieux (5 rangées de 10 sièges) */
@Service
public class SeatService {
    private static final String ROWS = "ABCDE";
    private static final int SEATS_PER_ROW = 10;

    @Autowired
    private ReservationSeatRepository seatRepository;

    /** Rangée → sièges : A → A1, A2... */
    public Map<String, List<String>> getPlan() {
        Map<String, List<String>> plan = new LinkedHashMap<>();

        for (char row : ROWS.toCharArray()) {
            List<String> seats = new ArrayList<>();

            for (int number = 1; number <= SEATS_PER_ROW; number++) {
                seats.add(row + String.valueOf(number));
            }

            plan.put(String.valueOf(row), seats);
        }

        return plan;
    }

    /** Vrai si tous ces sièges existent dans la salle */
    public boolean exist(Set<String> seats) {
        return getPlan().values().stream()
                .flatMap(List::stream)
                .toList()
                .containsAll(seats);
    }

    /** Les sièges déjà réservés pour cette représentation */
    public Set<String> getTakenSeats(Representation representation) {
        Set<String> taken = new HashSet<>();

        for (ReservationSeat seat : seatRepository.findByRepresentation(representation)) {
            taken.add(seat.getSeat());
        }

        return taken;
    }
}
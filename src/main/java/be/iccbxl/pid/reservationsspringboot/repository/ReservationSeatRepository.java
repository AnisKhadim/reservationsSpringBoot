package be.iccbxl.pid.reservationsspringboot.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.model.ReservationSeat;

public interface ReservationSeatRepository extends CrudRepository<ReservationSeat, Long> {
    List<ReservationSeat> findByRepresentation(Representation representation);
}
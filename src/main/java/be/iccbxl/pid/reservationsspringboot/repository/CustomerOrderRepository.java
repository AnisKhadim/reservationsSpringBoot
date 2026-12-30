package be.iccbxl.pid.reservationsspringboot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import be.iccbxl.pid.reservationsspringboot.model.CustomerOrder;
import be.iccbxl.pid.reservationsspringboot.model.User;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
    CustomerOrder findById(long id);

    List<CustomerOrder> findByUserOrderByIdDesc(User user);
}
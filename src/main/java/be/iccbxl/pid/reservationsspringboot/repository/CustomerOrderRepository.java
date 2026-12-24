package be.iccbxl.pid.reservationsspringboot.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import be.iccbxl.pid.reservationsspringboot.model.CustomerOrder;
import be.iccbxl.pid.reservationsspringboot.model.User;

public interface CustomerOrderRepository extends CrudRepository<CustomerOrder, Long> {
    CustomerOrder findById(long id);

    // Les plus récentes d'abord
    List<CustomerOrder> findByUserOrderByIdDesc(User user);
}
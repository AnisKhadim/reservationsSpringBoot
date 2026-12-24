package be.iccbxl.pid.reservationsspringboot.repository;

import org.springframework.data.repository.CrudRepository;

import be.iccbxl.pid.reservationsspringboot.model.CustomerOrder;

public interface CustomerOrderRepository extends CrudRepository<CustomerOrder, Long> {
    CustomerOrder findById(long id);
}
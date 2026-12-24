package be.iccbxl.pid.reservationsspringboot.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import be.iccbxl.pid.reservationsspringboot.model.CustomerOrder;
import be.iccbxl.pid.reservationsspringboot.repository.CustomerOrderRepository;

@Service
public class CustomerOrderService {
    @Autowired
    private CustomerOrderRepository orderRepository;

    public CustomerOrder getOrder(long id) {
        return orderRepository.findById(id);
    }

    public void addOrder(CustomerOrder order) {
        orderRepository.save(order);
    }
}
package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Orders;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public interface OrderService {

    List<Orders> getAllOrders();

    Optional<Orders> findById(Long id);

    Orders create(Orders order);

    Orders approve(Long orderId);


    Orders update(Long id, Orders order);

    void deleteById(Long id);
}

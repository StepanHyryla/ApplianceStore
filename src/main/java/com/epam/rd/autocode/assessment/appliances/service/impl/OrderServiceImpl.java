package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrdersRepository ordersRepository;
    @Override
    public List<Orders> getAllOrders() {
        return ordersRepository.findAll();
    }

    @Override
    public Optional<Orders> findById(Long id) {
        return ordersRepository.findById(id);
    }

    @Loggable
    @Override
    public Orders create(Orders order) {

        if (order.getApproved() == null) {
            order.setApproved(false);
        }

        return ordersRepository.save(order);
    }

    @Loggable
    @Override
    public Orders approve(Long orderId) {

        Orders order = ordersRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setApproved(true);
        return ordersRepository.save(order);
    }

    @Override
    public Orders update(Long id, Orders order) {

        Orders oldOrder = ordersRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        oldOrder.setId(order.getId());
        oldOrder.setClient(order.getClient());
        oldOrder.setEmployee(order.getEmployee());
        oldOrder.setOrderRowSet(order.getOrderRowSet());
        oldOrder.setApproved(order.getApproved());

        return ordersRepository.save(oldOrder);
    }

    @Loggable
    @Override
    public void deleteById(Long id) {
        ordersRepository.deleteById(id);
    }
}

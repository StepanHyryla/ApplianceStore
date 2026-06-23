package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrdersRepository ordersRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Orders order;
    private final Long orderId = 1L;

    @BeforeEach
    void setUp() {

        order = new Orders();
        order.setId(orderId);
        order.setApproved(false);
        order.setOrderRowSet(Collections.emptySet());
    }

    @Test
    void testGetAllOrders_ReturnsList() {

        List<Orders> ordersList = List.of(order);
        when(ordersRepository.findAll()).thenReturn(ordersList);

        List<Orders> result = orderService.getAllOrders();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(ordersRepository, times(1)).findAll();
    }

    @Test
    void testFindById_WhenIdExists_ReturnsOptionalWithOrder() {

        when(ordersRepository.findById(orderId)).thenReturn(Optional.of(order));

        Optional<Orders> result = orderService.findById(orderId);

        assertTrue(result.isPresent());
        assertEquals(orderId, result.get().getId());
        verify(ordersRepository, times(1)).findById(orderId);
    }

    @Test
    void testFindById_WhenIdDoesNotExist_ReturnsEmptyOptional() {

        when(ordersRepository.findById(orderId)).thenReturn(Optional.empty());

        Optional<Orders> result = orderService.findById(orderId);

        assertTrue(result.isEmpty());
        verify(ordersRepository, times(1)).findById(orderId);
    }

    @Test
    void testCreate_WhenApprovedIsNull_SetsApprovedToFalseAndSaves() {

        Orders inputOrder = new Orders();
        inputOrder.setApproved(null); // приходить як null

        when(ordersRepository.save(any(Orders.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Orders createdOrder = orderService.create(inputOrder);

        assertNotNull(createdOrder);
        assertFalse(createdOrder.getApproved());
        verify(ordersRepository, times(1)).save(inputOrder);
    }

    @Test
    void testCreate_WhenApprovedIsNotNull_KeepsOriginalValueAndSaves() {

        Orders inputOrder = new Orders();
        inputOrder.setApproved(true); // вже встановлено значення true

        when(ordersRepository.save(any(Orders.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Orders createdOrder = orderService.create(inputOrder);

        assertNotNull(createdOrder);
        assertTrue(createdOrder.getApproved());
        verify(ordersRepository, times(1)).save(inputOrder);
    }

    @Test
    void testApprove_WhenOrderExists_SetsApprovedToTrueAndSaves() {

        order.setApproved(false);
        when(ordersRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(ordersRepository.save(order)).thenReturn(order);

        Orders approvedOrder = orderService.approve(orderId);

        assertNotNull(approvedOrder);
        assertTrue(approvedOrder.getApproved());
        verify(ordersRepository, times(1)).findById(orderId);
        verify(ordersRepository, times(1)).save(order);
    }

    @Test
    void testApprove_WhenOrderDoesNotExist_ThrowsRuntimeException() {

        when(ordersRepository.findById(orderId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.approve(orderId);
        });

        assertEquals("Order not found", exception.getMessage());
        verify(ordersRepository, times(1)).findById(orderId);
        verify(ordersRepository, never()).save(any(Orders.class));
    }

    @Test
    void testUpdate_WhenOrderExists_UpdatesFieldsAndSaves() {

        Orders oldOrder = new Orders();
        oldOrder.setId(orderId);
        oldOrder.setApproved(false);

        Client newClient = new Client();
        Employee newEmployee = new Employee();

        Orders updatedInfo = new Orders();
        updatedInfo.setId(orderId);
        updatedInfo.setClient(newClient);
        updatedInfo.setEmployee(newEmployee);
        updatedInfo.setApproved(true);
        updatedInfo.setOrderRowSet(Collections.emptySet());

        when(ordersRepository.findById(orderId)).thenReturn(Optional.of(oldOrder));
        when(ordersRepository.save(oldOrder)).thenReturn(oldOrder);

        Orders result = orderService.update(orderId, updatedInfo);

        assertNotNull(result);
        assertEquals(newClient, oldOrder.getClient());
        assertEquals(newEmployee, oldOrder.getEmployee());
        assertTrue(oldOrder.getApproved());
        verify(ordersRepository, times(1)).findById(orderId);
        verify(ordersRepository, times(1)).save(oldOrder);
    }

    @Test
    void testUpdate_WhenOrderDoesNotExist_ThrowsRuntimeException() {

        when(ordersRepository.findById(orderId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.update(orderId, new Orders());
        });

        assertEquals("Order not found", exception.getMessage());
        verify(ordersRepository, times(1)).findById(orderId);
        verify(ordersRepository, never()).save(any(Orders.class));
    }

    @Test
    void testDeleteById_CallsRepositoryDelete() {

        orderService.deleteById(orderId);

        verify(ordersRepository, times(1)).deleteById(orderId);
    }
}
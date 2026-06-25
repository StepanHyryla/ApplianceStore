package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.OrdersDto;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrdersController.class)
@WithMockUser(roles = "EMPLOYEE")
class OrdersControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private ClientService clientService;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private ApplianceService applianceService;

    @MockBean
    private ModelMapper modelMapper;

    private Orders order;
    private Client client;
    private Employee employee;
    private Manufacturer manufacturer;
    private Appliance appliance;
    private OrdersDto ordersDto;

    @BeforeEach
    void setUp() {

        client = new Client();
        client.setId(1L);
        client.setName("JohnDoe");
        client.setEmail("john@example.com");
        client.setPassword("111111");
        client.setCard("1234567890123654");

        employee = new Employee();
        employee.setId(1L);
        employee.setName("AlexSmith");
        employee.setEmail("alex@example.com");
        employee.setPassword("qwerty12345");
        employee.setDepartment("Sales");

        manufacturer = new Manufacturer();
        manufacturer.setId(1L);
        manufacturer.setName("Samsung");


        appliance = new Appliance();
        appliance.setId(1L);
        appliance.setName("Fridge");
        appliance.setManufacturer(manufacturer);
        appliance.setCategory(Category.BIG);
        appliance.setModel("RF28");
        appliance.setPowerType(PowerType.AC220);
        appliance.setPower(300);
        appliance.setPrice(new java.math.BigDecimal("1000.00"));

        order = new Orders();
        order.setId(1L);
        order.setApproved(false);
        order.setClient(client);
        order.setEmployee(employee);
        order.setOrderRowSet(new HashSet<>());

        ordersDto = new OrdersDto();
        ordersDto.setId(1L);

    }

    @Test
    void shouldReturnOrdersPage() throws Exception {

        order.setApproved(true);

        when(orderService.getAllOrders()).thenReturn(List.of(order));
        when(modelMapper.map(any(Orders.class), eq(OrdersDto.class)))
                .thenReturn(ordersDto);

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/orders"))
                .andExpect(model().attributeExists("orders"));
    }

    @Test
    void shouldCreateOrder() throws Exception {

        UserDetails user = User.withUsername("client@test.com")
                .password("123")
                .roles("CLIENT")
                .build();

        when(clientService.findByEmail("client@test.com"))
                .thenReturn(Optional.of(client));

        when(employeeService.getAll())
                .thenReturn(List.of(employee));

        doAnswer(invocation -> {
            Orders savedOrder = invocation.getArgument(0);
            savedOrder.setId(1L);
            return null;
        }).when(orderService).create(any(Orders.class));

        mockMvc.perform(get("/orders/add")
                        .with(user(user)))
                .andExpect(status().is3xxRedirection());

        verify(orderService).create(any(Orders.class));
    }

    @Test
    void shouldShowEditOrderForm() throws Exception {

        when(orderService.getAllOrders()).thenReturn(List.of(order));
        when(modelMapper.map(order, OrdersDto.class))
                .thenReturn(ordersDto);

        mockMvc.perform(get("/orders/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/editOrder"))
                .andExpect(model().attributeExists("order"));
    }

    @Test
    void shouldShowChoiceApplianceForm() throws Exception {

        when(applianceService.getAll())
                .thenReturn(List.of(appliance));

        mockMvc.perform(get("/orders/1/choice-appliance"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/choiceAppliance"))
                .andExpect(model().attributeExists("appliances"));
    }


    @Test
    @WithMockUser(roles = "CLIENT")
    void shouldAddApplianceIntoOrder() throws Exception {

        when(orderService.getAllOrders())
                .thenReturn(List.of(order));

        when(applianceService.getAll())
                .thenReturn(List.of(appliance));

        mockMvc.perform(post("/orders/1/add-into-order")
                        .with(csrf())
                        .param("ordersId", "1")
                        .param("applianceId", "1")
                        .param("numbers", "2"))
                .andExpect(status().is3xxRedirection());

        verify(orderService).update(eq(1L), any(Orders.class));
    }

    @Test
    void shouldDeleteRowFromOrder() throws Exception {

        OrderRow row = new OrderRow();
        row.setId(10L);

        order.getOrderRowSet().add(row);

        when(orderService.getAllOrders())
                .thenReturn(List.of(order));

        mockMvc.perform(get("/orders/1/delete-row/10"))
                .andExpect(status().is3xxRedirection());

        verify(orderService).update(eq(1L), any(Orders.class));
    }

    @Test
    void shouldApproveOrder() throws Exception {

        when(orderService.getAllOrders())
                .thenReturn(List.of(order));

        mockMvc.perform(get("/orders/1/approved"))
                .andExpect(status().is3xxRedirection());

        verify(orderService).update(eq(1L), any(Orders.class));
    }

    @Test
    void shouldUnApproveOrder() throws Exception {

        order.setApproved(true);

        when(orderService.getAllOrders())
                .thenReturn(List.of(order));

        mockMvc.perform(get("/orders/1/unapproved"))
                .andExpect(status().is3xxRedirection());

        verify(orderService).update(eq(1L), any(Orders.class));
    }

    @Test
    void shouldDeleteOrder() throws Exception {

        mockMvc.perform(get("/orders/1/delete"))
                .andExpect(status().is3xxRedirection());

        verify(orderService).deleteById(1L);
    }
}
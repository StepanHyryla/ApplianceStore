package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.*;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = OrdersController.class)
@WithMockUser(username = "user@example.com")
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

    private Orders order;
    private Client client;
    private Employee employee;
    private Appliance appliance;
    private OrderRow orderRow;

    @BeforeEach
    void setUp() {

        client = new Client();
        client.setId(1L);
        client.setEmail("user@example.com");

        employee = new Employee();
        employee.setId(1L);
        employee.setEmail("emp@example.com");

        appliance = new Appliance();
        appliance.setId(1L);
        appliance.setPrice(BigDecimal.valueOf(100));

        orderRow = new OrderRow();
        orderRow.setId(1L);
        orderRow.setAppliance(appliance);
        orderRow.setNumber(2L);
        orderRow.setAmount(BigDecimal.valueOf(200));

        order = new Orders();
        order.setId(10L);
        order.setApproved(false);
        order.setClient(client);
        order.setEmployee(employee);

        Set<OrderRow> rowSet = new LinkedHashSet<>();
        rowSet.add(orderRow);
        order.setOrderRowSet(rowSet);
    }

    @Test
    void testGetAllOrders_FiltersOutUnapprovedAndEmptyOrders() throws Exception {

        Orders validUnapproved = order;

        Orders validApprovedEmpty = new Orders();
        validApprovedEmpty.setId(11L);
        validApprovedEmpty.setApproved(true);
        validApprovedEmpty.setOrderRowSet(Collections.emptySet());

        Orders invalidOrder = new Orders();
        invalidOrder.setId(12L);
        invalidOrder.setApproved(false);
        invalidOrder.setOrderRowSet(null);

        when(orderService.getAllOrders()).thenReturn(List.of(validUnapproved, validApprovedEmpty, invalidOrder));

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/orders"))
                .andExpect(model().attribute("orders", hasSize(2))); // Пропускає лише 2 з 3
    }

    @Test
    void testAddOrderForm_Success() throws Exception {

        when(clientService.findByEmail("user@example.com")).thenReturn(Optional.of(client));
        when(employeeService.getAll()).thenReturn(List.of(employee));

        doAnswer(invocation -> {
            Orders o = invocation.getArgument(0);
            o.setId(10L);
            return null;
        }).when(orderService).create(any(Orders.class));

        mockMvc.perform(get("/orders/add"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"));

        verify(orderService, times(1)).create(any(Orders.class));
    }

    @Test
    void testEditOrderForm_Success() throws Exception {

        when(orderService.getAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(get("/orders/10/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/editOrder"))
                .andExpect(model().attribute("order", order))
                .andExpect(model().attribute("rows", order.getOrderRowSet()));
    }

    @Test
    void testChoiceApplianceForm() throws Exception {

        List<Appliance> appliances = List.of(appliance);
        when(applianceService.getAll()).thenReturn(appliances);

        mockMvc.perform(get("/orders/10/choice-appliance"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/choiceAppliance"))
                .andExpect(model().attribute("ordersId", 10L))
                .andExpect(model().attribute("appliances", appliances));
    }

    @Test
    void testAddIntoOrder_Success() throws Exception {

        when(orderService.getAllOrders()).thenReturn(List.of(order));
        when(applianceService.getAll()).thenReturn(List.of(appliance));

        mockMvc.perform(post("/orders/10/add-into-order")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("ordersId", "10")
                        .param("applianceId", "1")
                        .param("numbers", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/choice-appliance"));

        verify(orderService, times(1)).update(eq(10L), any(Orders.class));
    }

    @Test
    void testDeleteRowFromOrder_Success() throws Exception {

        when(orderService.getAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(get("/orders/10/delete-row/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"));

        verify(orderService, times(1)).update(eq(10L), any(Orders.class));
    }

    @Test
    void testApproveOrder() throws Exception {

        when(orderService.getAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(get("/orders/10/approved"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));

        verify(orderService, times(1)).update(eq(10L), argThat(Orders::getApproved));
    }

    @Test
    void testUnApproveOrder() throws Exception {

        order.setApproved(true);
        when(orderService.getAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(get("/orders/10/unapproved"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));

        verify(orderService, times(1)).update(eq(10L), argThat(o -> !o.getApproved()));
    }

    @Test
    void testDeleteOrder() throws Exception {

        mockMvc.perform(get("/orders/10/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));

        verify(orderService, times(1)).deleteById(10L);
    }
}
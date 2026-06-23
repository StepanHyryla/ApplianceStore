package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
@WithMockUser(username = "alice.smith@store.com", roles = "EMPLOYEE")
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private OrderService orderService;

    private Employee employee;
    private final Long employeeId = 1L;

    @BeforeEach
    void setUp() {

        employee = new Employee();
        employee.setId(employeeId);
        employee.setName("Alice Smith");
        employee.setEmail("alice.smith@store.com");
    }

    @Test
    void testGetAllEmployees() throws Exception {

        List<Employee> employees = List.of(employee);
        when(employeeService.getAll()).thenReturn(employees);

        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/employees"))
                .andExpect(model().attribute("employees", employees));

        verify(employeeService, times(1)).getAll();
    }

    @Test
    void testAddEmployeeForm() throws Exception {

        mockMvc.perform(get("/employees/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"))
                .andExpect(model().attributeExists("employee"));
    }

    @Test
    void testSaveEmployee_WithInvalidData_ReturnsForm() throws Exception {

        mockMvc.perform(post("/employees/add-employee")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "")) // Пусте ім'я для створення помилки валідації
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"));

        verify(employeeService, never()).save(any(Employee.class));
    }

    @Test
    void testEditOwnProfileForm_WhenEmployeeExists_ReturnsForm() throws Exception {

        when(employeeService.getAll()).thenReturn(List.of(employee));

        mockMvc.perform(get("/employees/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/editEmployee"))
                .andExpect(model().attribute("employee", employee));
    }

    @Test
    void testDelete_WhenHasNoOrders_DeletesAndRedirects() throws Exception {

        when(orderService.getAllOrders()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/employees/{id}/delete", employeeId).param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances?lang=en"));

        verify(employeeService, times(1)).deleteById(employeeId);
    }

    @Test
    void testDelete_WhenHasOrders_RedirectsWithError() throws Exception {

        Orders order = new Orders();
        order.setEmployee(employee); // Працівник закріплений за замовленням
        when(orderService.getAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(get("/employees/{id}/delete", employeeId).param("lang", "uk"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees?error=has-orders&lang=uk"));

        verify(employeeService, never()).deleteById(anyLong());
    }

    @Test
    void testUpdateOwnProfile_WithInvalidData_ReturnsEditForm() throws Exception {

        mockMvc.perform(post("/employees/edit")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/editEmployee"));

        verify(employeeService, never()).update(any(Employee.class));
    }

    @Test
    void testDeleteOwnProfile_WhenHasNoOrders_DeletesLogsOutAndRedirects() throws Exception {

        when(employeeService.getAll()).thenReturn(List.of(employee));
        when(orderService.getAllOrders()).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/employees/delete")
                        .with(csrf())
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances?langen"));

        verify(employeeService, times(1)).deleteById(employeeId);
    }

    @Test
    void testDeleteOwnProfile_WhenHasOrders_RedirectsToAppliancesWithError() throws Exception {

        when(employeeService.getAll()).thenReturn(List.of(employee));

        Orders order = new Orders();
        order.setEmployee(employee);
        when(orderService.getAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(post("/employees/delete")
                        .with(csrf())
                        .param("lang", "uk"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances?error=has-orders&lang=uk"));

        verify(employeeService, never()).deleteById(anyLong());
    }
}
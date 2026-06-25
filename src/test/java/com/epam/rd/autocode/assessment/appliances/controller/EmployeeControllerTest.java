package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
@WithMockUser(roles = "EMPLOYEE")
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private OrderService orderService;

    @MockBean
    private ModelMapper modelMapper;

    private Employee employee;
    private EmployeeDto employeeDto;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(1L);
        employee.setName("AlexSmith");
        employee.setEmail("alex@example.com");
        employee.setPassword("qwerty12345");
        employee.setDepartment("Sales");

        employeeDto = new EmployeeDto();
        employeeDto.setId(1L);
        employeeDto.setName("AlexSmith");
        employeeDto.setEmail("alex@example.com");
        employeeDto.setPassword("qwerty12345");
        employeeDto.setDepartment("Sales");
    }

    @Test
    void getAllEmployees_ShouldReturnListViewWithPagination() throws Exception {
        List<Employee> employees = List.of(employee);
        when(employeeService.getAll()).thenReturn(employees);
        when(modelMapper.map(any(Employee.class), eq(EmployeeDto.class))).thenReturn(employeeDto);

        mockMvc.perform(get("/employees")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/employees"))
                .andExpect(model().attributeExists("employees", "currentPage", "totalPages", "totalItems"))
                .andExpect(model().attribute("currentPage", 0))
                .andExpect(model().attribute("totalItems", 1L));

        verify(employeeService, times(1)).getAll();
    }

    @Test
    void addEmployeeForm_ShouldReturnNewEmployeeView() throws Exception {
        mockMvc.perform(get("/employees/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"))
                .andExpect(model().attributeExists("employee"));
    }

    @Test
    void saveEmployee_ValidDto_ShouldRedirectToEmployees() throws Exception {
        when(modelMapper.map(any(EmployeeDto.class), eq(Employee.class))).thenReturn(employee);

        mockMvc.perform(post("/employees/add-employee")
                        .with(csrf())
                        .flashAttr("employee", employeeDto)
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees?lang=en"));

        verify(employeeService, times(1)).save(any(Employee.class));
    }

    @Test
    void saveEmployee_InvalidDto_ShouldReturnFormWithErrors() throws Exception {
        mockMvc.perform(post("/employees/add-employee")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"));

        verify(employeeService, never()).save(any());
    }

    @Test
    @WithMockUser(username = "alex@example.com")
    void editOwnProfileForm_ExistingEmployee_ShouldReturnEditView() throws Exception {
        when(employeeService.getAll()).thenReturn(List.of(employee));
        when(modelMapper.map(any(Employee.class), eq(EmployeeDto.class))).thenReturn(employeeDto);

        mockMvc.perform(get("/employees/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/editEmployee"))
                .andExpect(model().attributeExists("employee"));
    }

    @Test
    @WithMockUser(username = "unknown@example.com")
    void editOwnProfileForm_NonExistingEmployee_ShouldFail() throws Exception {
        when(employeeService.getAll()).thenReturn(List.of(employee));

        mockMvc.perform(get("/employees/edit"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void updateOwnProfile_ValidDto_ShouldUpdateAndRedirect() throws Exception {
        when(modelMapper.map(any(EmployeeDto.class), eq(Employee.class))).thenReturn(employee);

        mockMvc.perform(post("/employees/edit")
                        .with(csrf())
                        .flashAttr("employee", employeeDto)
                        .param("lang", "uk"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances?lang=uk"));

        verify(employeeService, times(1)).update(any(Employee.class));
    }

    @Test
    void updateOwnProfile_InvalidDto_ShouldReturnEditForm() throws Exception {
        mockMvc.perform(post("/employees/edit")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/editEmployee"));

        verify(employeeService, never()).update(any());
    }

    @Test
    void delete_NoOrders_ShouldDeleteAndRedirect() throws Exception {
        when(orderService.getAllOrders()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/employees/1/delete")
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees?lang=en"));

        verify(employeeService, times(1)).deleteById(1L);
    }

    @Test
    void delete_WithOrders_ShouldRedirectWithErrorParam() throws Exception {
        Orders order = new Orders();
        order.setEmployee(employee);
        when(orderService.getAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(get("/employees/1/delete")
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees?error=has-orders&lang=en"));

        verify(employeeService, never()).deleteById(anyLong());
    }

    @Test
    @WithMockUser(username = "alex@example.com")
    void deleteOwnProfile_NoOrders_ShouldDeleteLogoutAndRedirect() throws Exception {
        when(employeeService.getAll()).thenReturn(List.of(employee));
        when(orderService.getAllOrders()).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/employees/delete")
                        .with(csrf())
                        .param("lang", "uk"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances?lang=uk"));

        verify(employeeService, times(1)).deleteById(1L);
    }

    @Test
    @WithMockUser(username = "alex@example.com")
    void deleteOwnProfile_WithOrders_ShouldRedirectWithApplianceError() throws Exception {
        Orders order = new Orders();
        order.setEmployee(employee);

        when(employeeService.getAll()).thenReturn(List.of(employee));
        when(orderService.getAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(post("/employees/delete")
                        .with(csrf())
                        .param("lang", "uk"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances?error=has-orders&lang=uk"));

        verify(employeeService, never()).deleteById(anyLong());
    }
}
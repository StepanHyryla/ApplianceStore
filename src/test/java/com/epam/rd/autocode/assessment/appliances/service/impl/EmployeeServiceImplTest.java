package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private final Long employeeId = 1L;
    private final String rawPassword = "employeePassword123";
    private final String encodedPassword = "$2a$10$encodedBcryptHashForEmployee";

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(employeeId);
        employee.setName("Alice Smith");
        employee.setEmail("alice.smith@store.com");
        employee.setPassword(rawPassword);
    }

    @Test
    void testGetAll_ReturnsList() {

        List<Employee> employees = List.of(employee);
        when(employeeRepository.findAll()).thenReturn(employees);

        List<Employee> result = employeeService.getAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Alice Smith", result.get(0).getName());
        verify(employeeRepository, times(1)).findAll();
    }

    @Test
    void testFindById_WhenIdExists_ReturnsOptionalWithEmployee() {

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        Optional<Employee> result = employeeService.findById(employeeId);

        assertTrue(result.isPresent());
        assertEquals("alice.smith@store.com", result.get().getEmail());
        verify(employeeRepository, times(1)).findById(employeeId);
    }

    @Test
    void testFindById_WhenIdDoesNotExist_ReturnsEmptyOptional() {

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        Optional<Employee> result = employeeService.findById(employeeId);

        assertTrue(result.isEmpty());
        verify(employeeRepository, times(1)).findById(employeeId);
    }

    @Test
    void testFindByEmail_ReturnsOptionalWithEmployee() {

        String email = "alice.smith@store.com";
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.of(employee));

        Optional<Employee> result = employeeService.findByEmail(email);

        assertTrue(result.isPresent());
        assertEquals(email, result.get().getEmail());
        verify(employeeRepository, times(1)).findByEmail(email);
    }

    @Test
    void testSave_NewEmployeeWithPassword_EncodesPasswordAndSaves() {

        Employee newEmployee = new Employee();
        newEmployee.setId(null); // Новий співробітник
        newEmployee.setPassword(rawPassword);

        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Employee savedEmployee = employeeService.save(newEmployee);

        assertNotNull(savedEmployee);
        assertEquals(encodedPassword, savedEmployee.getPassword());
        verify(passwordEncoder, times(1)).encode(rawPassword);
        verify(employeeRepository, times(1)).save(newEmployee);
    }

    @Test
    void testSave_NewEmployeeWithNullPassword_DoesNotEncodeAndSaves() {

        Employee newEmployee = new Employee();
        newEmployee.setId(null);
        newEmployee.setPassword(null);

        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Employee savedEmployee = employeeService.save(newEmployee);

        assertNotNull(savedEmployee);
        assertNull(savedEmployee.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
        verify(employeeRepository, times(1)).save(newEmployee);
    }

    @Test
    void testUpdate_WithRawPassword_EncodesPasswordAndSaves() {

        employee.setPassword(rawPassword);
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(employeeRepository.save(employee)).thenReturn(employee);

        Employee updatedEmployee = employeeService.update(employee);

        assertEquals(encodedPassword, updatedEmployee.getPassword());
        verify(passwordEncoder, times(1)).encode(rawPassword);
        verify(employeeRepository, times(1)).save(employee);
    }

    @Test
    void testUpdate_WithAlreadyEncodedPasswordPrefix2a_DoesNotEncodeAndSaves() {

        String bcryptPassword2a = "$2a$10$alreadyencodedhash2a";
        employee.setPassword(bcryptPassword2a);
        when(employeeRepository.save(employee)).thenReturn(employee);

        Employee updatedEmployee = employeeService.update(employee);

        assertEquals(bcryptPassword2a, updatedEmployee.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
        verify(employeeRepository, times(1)).save(employee);
    }

    @Test
    void testUpdate_WithAlreadyEncodedPasswordPrefix2b_DoesNotEncodeAndSaves() {

        String bcryptPassword2b = "$2b$10$alreadyencodedhash2b";
        employee.setPassword(bcryptPassword2b);
        when(employeeRepository.save(employee)).thenReturn(employee);

        Employee updatedEmployee = employeeService.update(employee);

        assertEquals(bcryptPassword2b, updatedEmployee.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
        verify(employeeRepository, times(1)).save(employee);
    }

    @Test
    void testUpdate_WithNullPassword_DoesNotEncodeAndSaves() {

        employee.setPassword(null);
        when(employeeRepository.save(employee)).thenReturn(employee);

        Employee updatedEmployee = employeeService.update(employee);

        assertNull(updatedEmployee.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
        verify(employeeRepository, times(1)).save(employee);
    }

    @Test
    void testDeleteById_CallsRepositoryDelete() {

        employeeService.deleteById(employeeId);

        verify(employeeRepository, times(1)).deleteById(employeeId);
    }
}
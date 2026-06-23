package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public interface EmployeeService {

    List<Employee> getAll();

    Optional<Employee> findById(Long id);

    Employee update(Employee employee);

    Employee save(Employee employee);

    void deleteById(Long id);

    Optional<Employee> findByEmail(String email);

}

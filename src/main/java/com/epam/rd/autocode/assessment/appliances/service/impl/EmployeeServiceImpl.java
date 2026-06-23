package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import jakarta.persistence.EntityManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    private final BCryptPasswordEncoder passwordEncoder;

    private EntityManager entityManager;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               BCryptPasswordEncoder passwordEncoder,
                               EntityManager entityManager) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.entityManager = entityManager;
    }

    @Override
    public List<Employee> getAll() {

        return employeeRepository.findAll();
    }

    @Override
    public Optional<Employee> findById(Long id) {
        return employeeRepository.findById(id);
    }

    @Loggable
    @Override
    @Transactional
    public Employee update(Employee employee) {


        if (employee.getPassword() != null
                && !employee.getPassword().startsWith("$2a$")
                && !employee.getPassword().startsWith("$2b$")) {
            employee.setPassword(passwordEncoder.encode(employee.getPassword()));
        }

        return employeeRepository.save(employee);
    }



    @Loggable
    @Override
    @Transactional
    public Employee save(Employee employee) {

        if (employee.getId() == null && employee.getPassword() != null) {

            employee.setPassword(passwordEncoder.encode(employee.getPassword()));
        }

        return employeeRepository.save(employee);
    }

    @Override
    public Optional<Employee> findByEmail(String email) {
        return employeeRepository.findByEmail(email);
    }

    @Loggable
    @Override
    @Transactional
    public void deleteById(Long id) {
        employeeRepository.deleteById(id);
    }


}

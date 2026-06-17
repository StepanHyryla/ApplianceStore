package com.epam.rd.autocode.assessment.appliances.security;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DatabasePasswordHasher implements CommandLineRunner {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public DatabasePasswordHasher(ClientRepository clientRepository,
                                  EmployeeRepository employeeRepository,
                                  BCryptPasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        for (Client client : clientRepository.findAll()) {
            String password = client.getPassword();

            if (password != null && !password.startsWith("$2a$") && !password.startsWith("$2b$")) {
                client.setPassword(passwordEncoder.encode(password));
                clientRepository.save(client);
            }
        }

        for (Employee employee : employeeRepository.findAll()) {
            String password = employee.getPassword();

            if (password !=null && !password.startsWith("$2a$") && !password.startsWith("$2b$")) {
                employee.setPassword(passwordEncoder.encode(password));
                employeeRepository.save(employee);
            }
        }
    }
}

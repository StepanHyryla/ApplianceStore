package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.persistence.EntityManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ClientServiceImpl implements ClientService {


    private final ClientRepository clientRepository;

    private final BCryptPasswordEncoder passwordEncoder;

    private EntityManager entityManager;

    public ClientServiceImpl(ClientRepository clientRepository,
                             BCryptPasswordEncoder passwordEncoder,
                             EntityManager entityManager) {
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.entityManager = entityManager;
    }

    @Override
    public List<Client> getAll() {

        return clientRepository.findAll();
    }

    @Override
    public Optional<Client> findById(Long id) {
        return clientRepository.findById(id);
    }

    @Loggable
    @Override
    @Transactional
    public Client update(Client client) {

        if (client.getPassword() != null
                && !client.getPassword().startsWith("$2a$")
                && !client.getPassword().startsWith("$2b$")) {
            client.setPassword(passwordEncoder.encode(client.getPassword()));
        }
        return clientRepository.save(client);
    }

    @Loggable
    @Override
    @Transactional
    public Client save(Client client) {



        if (client.getId() == null && client.getPassword() != null) {
            client.setPassword(passwordEncoder.encode(client.getPassword()));
        }

        return clientRepository.save(client);
    }

    @Override
    public Optional<Client> findByEmail(String email) {
        return clientRepository.findByEmail(email);
    }

    @Loggable
    @Override
    @Transactional
    public void deleteById(Long id) {
        clientRepository.deleteById(id);
    }
}

package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public interface ClientService {

    List<Client> getAll();

    Optional<Client> findById(Long id);

    Client update(Client client);

    Client save(Client client);

    void deleteById(Long id);

    Optional<Client> findByEmail(String email);
}

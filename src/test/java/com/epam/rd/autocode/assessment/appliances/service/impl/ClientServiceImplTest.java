package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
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
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client client;
    private final Long clientId = 1L;
    private final String rawPassword = "mySecretPassword";
    private final String encodedPassword = "$2a$10$encodedPasswordHashHere";

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setId(clientId);
        client.setName("John Doe");
        client.setEmail("john.doe@example.com");
        client.setPassword(rawPassword);
    }

    @Test
    void testGetAll_ReturnsList() {

        List<Client> clients = List.of(client);
        when(clientRepository.findAll()).thenReturn(clients);

        List<Client> result = clientService.getAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(clientRepository, times(1)).findAll();
    }

    @Test
    void testFindById_WhenIdExists_ReturnsOptionalWithClient() {

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));

        Optional<Client> result = clientService.findById(clientId);

        assertTrue(result.isPresent());
        assertEquals("john.doe@example.com", result.get().getEmail());
        verify(clientRepository, times(1)).findById(clientId);
    }

    @Test
    void testFindById_WhenIdDoesNotExist_ReturnsEmptyOptional() {

        when(clientRepository.findById(clientId)).thenReturn(Optional.empty());

        Optional<Client> result = clientService.findById(clientId);

        assertTrue(result.isEmpty());
        verify(clientRepository, times(1)).findById(clientId);
    }

    @Test
    void testFindByEmail_ReturnsOptionalWithClient() {

        String email = "john.doe@example.com";
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));

        Optional<Client> result = clientService.findByEmail(email);

        assertTrue(result.isPresent());
        assertEquals(email, result.get().getEmail());
        verify(clientRepository, times(1)).findByEmail(email);
    }

    @Test
    void testSave_NewClientWithPassword_EncodesPasswordAndSaves() {

        Client newClient = new Client();
        newClient.setId(null); // Новий клієнт
        newClient.setPassword(rawPassword);

        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client savedClient = clientService.save(newClient);

        assertNotNull(savedClient);
        assertEquals(encodedPassword, savedClient.getPassword());
        verify(passwordEncoder, times(1)).encode(rawPassword);
        verify(clientRepository, times(1)).save(newClient);
    }

    @Test
    void testSave_NewClientWithNullPassword_DoesNotEncodeAndSaves() {

        Client newClient = new Client();
        newClient.setId(null);
        newClient.setPassword(null);

        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client savedClient = clientService.save(newClient);

        assertNotNull(savedClient);
        assertNull(savedClient.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
        verify(clientRepository, times(1)).save(newClient);
    }

    @Test
    void testUpdate_WithRawPassword_EncodesPasswordAndSaves() {

        client.setPassword(rawPassword);
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(clientRepository.save(client)).thenReturn(client);

        Client updatedClient = clientService.update(client);

        assertEquals(encodedPassword, updatedClient.getPassword());
        verify(passwordEncoder, times(1)).encode(rawPassword);
        verify(clientRepository, times(1)).save(client);
    }

    @Test
    void testUpdate_WithAlreadyEncodedPasswordPrefix2a_DoesNotEncodeAndSaves() {

        String bcryptPassword2a = "$2a$10$alreadyencodedhash";
        client.setPassword(bcryptPassword2a);
        when(clientRepository.save(client)).thenReturn(client);

        Client updatedClient = clientService.update(client);

        assertEquals(bcryptPassword2a, updatedClient.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
        verify(clientRepository, times(1)).save(client);
    }

    @Test
    void testUpdate_WithAlreadyEncodedPasswordPrefix2b_DoesNotEncodeAndSaves() {

        String bcryptPassword2b = "$2b$10$alreadyencodedhash";
        client.setPassword(bcryptPassword2b);
        when(clientRepository.save(client)).thenReturn(client);

        Client updatedClient = clientService.update(client);

        assertEquals(bcryptPassword2b, updatedClient.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
        verify(clientRepository, times(1)).save(client);
    }

    @Test
    void testUpdate_WithNullPassword_DoesNotEncodeAndSaves() {

        client.setPassword(null);
        when(clientRepository.save(client)).thenReturn(client);

        Client updatedClient = clientService.update(client);

        assertNull(updatedClient.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
        verify(clientRepository, times(1)).save(client);
    }

    @Test
    void testDeleteById_CallsRepositoryDelete() {

        clientService.deleteById(clientId);

        verify(clientRepository, times(1)).deleteById(clientId);
    }
}
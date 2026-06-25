package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.UserRegistrationDto;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoginController.class)
@WithMockUser
class LoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClientService clientService;

    @MockBean
    private ModelMapper modelMapper;

    private UserRegistrationDto registrationDto;
    private Client client;

    @BeforeEach
    void setUp() {
        registrationDto = new UserRegistrationDto();
        registrationDto.setName("JaneDoe");
        registrationDto.setEmail("jane@example.com");
        registrationDto.setPassword("password123");
        registrationDto.setCard("1234567890123456");

        client = new Client();
        client.setId(1L);
        client.setName("JaneDoe");
        client.setEmail("jane@example.com");
        client.setCard("1234567890123456");
    }

    @Test
    void addClientForm_ShouldReturnNewClientView() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"))
                .andExpect(model().attributeExists("client"));
    }

    @Test
    void saveClient_ValidDto_ShouldRedirectToLogin() throws Exception {
        when(clientService.getAll()).thenReturn(List.of());
        when(modelMapper.map(any(UserRegistrationDto.class), eq(Client.class))).thenReturn(client);

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .flashAttr("client", registrationDto)
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?lang=en"));

        verify(clientService, times(1)).save(any(Client.class));
    }

    @Test
    void saveClient_DuplicateEmail_ShouldReturnFormWithErrors() throws Exception {
        Client existingClient = new Client();
        existingClient.setEmail("jane@example.com");

        when(clientService.getAll()).thenReturn(List.of(existingClient));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .flashAttr("client", registrationDto))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"))
                .andExpect(model().attributeHasFieldErrors("client", "email"));

        verify(clientService, never()).save(any());
    }

    @Test
    void saveClient_InvalidBindingResult_ShouldReturnFormWithErrors() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"));

        verify(clientService, never()).save(any());
    }
}
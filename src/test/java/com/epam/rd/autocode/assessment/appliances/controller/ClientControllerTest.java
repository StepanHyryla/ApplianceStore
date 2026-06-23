package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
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

@WebMvcTest(ClientController.class)
@WithMockUser(username = "john.doe@example.com", roles = "CLIENT")
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClientService clientService;

    @MockBean
    private OrderService orderService;

    private Client client;
    private final Long clientId = 1L;

    @BeforeEach
    void setUp() {

        client = new Client();
        client.setId(clientId);
        client.setName("John Doe");
        client.setEmail("john.doe@example.com");
    }

    @Test
    void testGetAllClients() throws Exception {

        List<Client> clients = List.of(client);
        when(clientService.getAll()).thenReturn(clients);

        mockMvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/clients"))
                .andExpect(model().attribute("clients", clients));

        verify(clientService, times(1)).getAll();
    }

    @Test
    void testAddClientForm() throws Exception {

        mockMvc.perform(get("/clients/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"))
                .andExpect(model().attributeExists("client"));
    }

    @Test
    void testSaveClient_WithInvalidData_ReturnsForm() throws Exception {

        mockMvc.perform(post("/clients/add-client")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "")) // Порожнє ім'я для трігеру помилки валідації
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"));

        verify(clientService, never()).save(any(Client.class));
    }

    @Test
    void testUpdateOwnProfile_WithInvalidData_ReturnsEditForm() throws Exception {

        mockMvc.perform(post("/clients/edit")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "")) // Порожнє ім'я для трігеру помилки валідації
                .andExpect(status().isOk())
                .andExpect(view().name("client/editClient"));

        verify(clientService, never()).update(any(Client.class));
    }

    @Test
    void testDeleteClient_WhenHasNoOrders_DeletesAndRedirects() throws Exception {

        when(orderService.getAllOrders()).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/clients/{id}/delete", clientId)
                        .with(csrf())
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients?lang=en"));

        verify(clientService, times(1)).deleteById(clientId);
    }

    @Test
    void testDeleteClient_WhenHasOrders_RedirectsWithError() throws Exception {

        Orders order = new Orders();
        order.setClient(client);
        when(orderService.getAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(post("/clients/{id}/delete", clientId)
                        .with(csrf())
                        .param("lang", "uk"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients?error=has-orders&lang=uk"));

        verify(clientService, never()).deleteById(anyLong());
    }

    @Test
    void testEditOwnProfileForm_WhenClientExists_ReturnsForm() throws Exception {

        when(clientService.getAll()).thenReturn(List.of(client));

        mockMvc.perform(get("/clients/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/editClient"))
                .andExpect(model().attribute("client", client));
    }

    @Test
    void testDeleteOwnProfile_WhenHasNoOrders_DeletesLogsOutAndRedirects() throws Exception {

        when(clientService.getAll()).thenReturn(List.of(client));
        when(orderService.getAllOrders()).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/clients/delete")
                        .with(csrf())
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances?lang=en"));

        verify(clientService, times(1)).deleteById(clientId);
    }

    @Test
    void testDeleteOwnProfile_WhenHasOrders_RedirectsToAppliancesWithError() throws Exception {

        when(clientService.getAll()).thenReturn(List.of(client));

        Orders order = new Orders();
        order.setClient(client);
        when(orderService.getAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(post("/clients/delete")
                        .with(csrf())
                        .param("lang", "uk"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances?error=has-orders&lang=uk"));

        verify(clientService, never()).deleteById(anyLong());
    }
}
package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.exception.GlobalExceptionHandler;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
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

@WebMvcTest(ClientController.class)
@Import(GlobalExceptionHandler.class)
@WithMockUser(roles = "EMPLOYEE")
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClientService clientService;

    @MockBean
    private OrderService orderService;

    @MockBean
    private ModelMapper modelMapper;

    private Client client;
    private ClientDto clientDto;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setId(1L);
        client.setName("JohnDoe");
        client.setEmail("john@example.com");
        client.setPassword("111111");
        client.setCard("1234567890123654");

        clientDto = new ClientDto();
        clientDto.setId(1L);
        clientDto.setName("JohnDoe");
        clientDto.setEmail("john@example.com");
        clientDto.setPassword("111111");
        clientDto.setCard("1234567890123654");
    }

    @Test
    void getAllClients_ShouldReturnListViewWithPagination() throws Exception {
        List<Client> clients = List.of(client);
        when(clientService.getAll()).thenReturn(clients);
        when(modelMapper.map(any(Client.class), eq(ClientDto.class))).thenReturn(clientDto);

        mockMvc.perform(get("/clients")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/clients"))
                .andExpect(model().attributeExists("clients", "currentPage", "totalPages", "totalItems"))
                .andExpect(model().attribute("currentPage", 0))
                .andExpect(model().attribute("totalItems", 1L));

        verify(clientService, times(1)).getAll();
    }

    @Test
    void addClientForm_ShouldReturnNewClientView() throws Exception {
        mockMvc.perform(get("/clients/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"))
                .andExpect(model().attributeExists("client"));
    }

    @Test
    void saveClient_ValidDto_ShouldRedirectToClients() throws Exception {
        when(modelMapper.map(any(ClientDto.class), eq(Client.class))).thenReturn(client);

        mockMvc.perform(post("/clients/add-client")
                        .with(csrf())
                        .flashAttr("client", clientDto))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"));

        verify(clientService, times(1)).save(any(Client.class));
    }

    @Test
    void saveClient_InvalidDto_ShouldReturnFormWithErrors() throws Exception {

        clientDto.setName("");

        mockMvc.perform(post("/clients/add-client")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"));

        verify(clientService, never()).save(any());
    }

    @Test
    @WithMockUser(username = "john@example.com")
    void editOwnProfileForm_ExistingClient_ShouldReturnEditView() throws Exception {
        when(clientService.getAll()).thenReturn(List.of(client));
        when(modelMapper.map(any(Client.class), eq(ClientDto.class))).thenReturn(clientDto);

        mockMvc.perform(get("/clients/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/editClient"))
                .andExpect(model().attributeExists("client"));
    }

    @Test
    @WithMockUser(username = "unknown@example.com")
    void editOwnProfileForm_NonExistingClient_ShouldThrowException() throws Exception {
        when(clientService.getAll()).thenReturn(List.of(client));

        mockMvc.perform(get("/clients/edit"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateOwnProfile_ValidDto_ShouldUpdateAndRedirect() throws Exception {
        when(modelMapper.map(any(ClientDto.class), eq(Client.class))).thenReturn(client);

        mockMvc.perform(post("/clients/edit")
                        .with(csrf())
                        .flashAttr("client", clientDto)
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances?lang=en"));

        verify(clientService, times(1)).update(any(Client.class));
    }

    @Test
    void updateOwnProfile_InvalidDto_ShouldReturnEditForm() throws Exception {
        mockMvc.perform(post("/clients/edit")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("client/editClient"));

        verify(clientService, never()).update(any());
    }

    @Test
    void deleteClient_NoOrders_ShouldDeleteAndRedirect() throws Exception {
        when(orderService.getAllOrders()).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/clients/1/delete")
                        .with(csrf())
                        .param("lang", "uk"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients?lang=uk"));

        verify(clientService, times(1)).deleteById(1L);
    }

    @Test
    void deleteClient_WithOrders_ShouldRedirectWithErrorParam() throws Exception {
        Orders order = new Orders();
        order.setClient(client);

        when(orderService.getAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(post("/clients/1/delete")
                        .with(csrf())
                        .param("lang", "uk"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients?error=has-orders&lang=uk"));

        verify(clientService, never()).deleteById(anyLong());
    }

    @Test
    @WithMockUser(username = "john@example.com")
    void deleteOwnProfile_NoOrders_ShouldDeleteLogoutAndRedirect() throws Exception {
        when(clientService.getAll()).thenReturn(List.of(client));
        when(orderService.getAllOrders()).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/clients/delete")
                        .with(csrf())
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances?lang=en"));

        verify(clientService, times(1)).deleteById(1L);
    }

    @Test
    @WithMockUser(username = "john@example.com")
    void deleteOwnProfile_WithOrders_ShouldRedirectWithApplianceError() throws Exception {
        Orders order = new Orders();
        order.setClient(client);

        when(clientService.getAll()).thenReturn(List.of(client));
        when(orderService.getAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(post("/clients/delete")
                        .with(csrf())
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances?error=has-orders&lang=en"));

        verify(clientService, never()).deleteById(anyLong());
    }
}
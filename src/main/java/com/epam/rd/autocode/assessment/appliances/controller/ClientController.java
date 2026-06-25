package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.exception.ClientNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;
    private final OrderService orderService;
    private final ModelMapper modelMapper;

    @GetMapping
    public String getAllClients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {

        List<ClientDto> allClients = clientService.getAll().stream()
                .map(client -> modelMapper.map(client, ClientDto.class))
                .toList();


        Pageable pageable = PageRequest.of(page, size);


        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allClients.size());


        List<ClientDto> pageContent = (start <= end) ? allClients.subList(start, end) : List.of();


        Page<ClientDto> clientPage = new PageImpl<>(pageContent, pageable, allClients.size());


        model.addAttribute("clients", clientPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", clientPage.getTotalPages());
        model.addAttribute("totalItems", clientPage.getTotalElements());

        return "client/clients";
    }

    @GetMapping("/add")
    public String addClientForm(Model model) {
        model.addAttribute("client", new ClientDto());
        return "client/newClient";
    }

    @PostMapping("/add-client")
    public String saveClient(@Valid @ModelAttribute("client") ClientDto clientDto,
                             BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "client/newClient";
        }
        Client client = modelMapper.map(clientDto, Client.class);
        clientService.save(client);
        return "redirect:/clients";
    }

    @PostMapping("/edit")
    public String updateOwnProfile(@Valid @ModelAttribute("client") ClientDto clientDto,
                                   BindingResult bindingResult,
                                   @RequestParam(required = false) String lang) {
        if (bindingResult.hasErrors()) {
            return "client/editClient";
        }
        Client client = modelMapper.map(clientDto, Client.class);
        clientService.update(client);

        String redirectUrl = "redirect:/appliances";
        if (lang != null) {
            redirectUrl += "?lang=" + lang;
        }
        return redirectUrl;
    }

    @GetMapping("/edit")
    public String editOwnProfileForm(Model model, Principal principal) {
        String currentUsername = principal.getName();
        Client client = clientService.getAll().stream()
                .filter(c -> c.getEmail().equals(currentUsername) || c.getName().equals(currentUsername))
                .findFirst()
                .orElseThrow(() -> new ClientNotFoundException("Client not found: " + currentUsername));

        ClientDto clientDto = modelMapper.map(client, ClientDto.class);
        model.addAttribute("client", clientDto);
        return "client/editClient";
    }

    @PostMapping("/{id}/delete")
    public String deleteClient(@PathVariable Long id, @RequestParam(required = false) String lang) {
        List<Orders> ordersList = orderService.getAllOrders().stream()
                .filter(orders -> orders.getClient() != null && orders.getClient().getId().equals(id))
                .toList();

        if (!ordersList.isEmpty()) {
            String redirectUrl = "redirect:/clients?error=has-orders";
            if (lang != null) redirectUrl += "&lang=" + lang;
            return redirectUrl;
        }

        clientService.deleteById(id);
        String redirectUrl = "redirect:/clients";
        if (lang != null) redirectUrl += "?lang=" + lang;
        return redirectUrl;
    }

    @PostMapping("/delete")
    public String deleteOwnProfile(Principal principal, HttpServletRequest request, HttpServletResponse response, @RequestParam(required = false) String lang) {
        String currentUsername = principal.getName();
        Client client = clientService.getAll().stream()
                .filter(c -> c.getEmail().equals(currentUsername) || c.getName().equals(currentUsername))
                .findFirst()
                .orElse(null);

        if (client != null) {
            List<Orders> ordersList = orderService.getAllOrders().stream()
                    .filter(o -> o.getClient() != null && o.getClient().getId().equals(client.getId()))
                    .toList();

            if (!ordersList.isEmpty()) {
                String redirectUrl = "redirect:/appliances?error=has-orders";
                if (lang != null) redirectUrl += "&lang=" + lang;
                return redirectUrl;
            }

            clientService.deleteById(client.getId());
            org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null) {
                new SecurityContextLogoutHandler().logout(request, response, authentication);
            }
        }

        String redirectUrl = "redirect:/appliances";
        if (lang != null) redirectUrl += "?lang=" + lang;
        return redirectUrl;
    }
}
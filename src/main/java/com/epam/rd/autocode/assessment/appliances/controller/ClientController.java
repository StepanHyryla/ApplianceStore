package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

    @GetMapping
    public String getAllClients(Model model) {

        model.addAttribute("clients", clientService.getAll());
        return "client/clients";
    }

    @GetMapping("/add")
    public String addClientForm(Model model) {

        model.addAttribute("client", new Client());
        return "client/newClient";
    }

    @PostMapping("/add-client")
    public String saveClient (@Valid @ModelAttribute("client") Client client,
                              BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "client/newClient";
        }
        clientService.save(client);
        return "redirect:/clients";
    }

    @PostMapping("/edit")
    public String updateOwnProfile(@Valid @ModelAttribute Client client,
                                   BindingResult bindingResult,
                                   @RequestParam(required = false) String lang) {
        if (bindingResult.hasErrors()) {
            return "client/editClient";
        }
        clientService.update(client);

        String redirectUrl = "redirect:/appliances";
        if (lang != null) {
            redirectUrl +="?lang=" + lang;
        }
        return redirectUrl;
    }

    @PostMapping("/{id}/delete")
    public String deleteClient (@PathVariable Long id, @RequestParam(required = false) String lang) {
        List<Orders> ordersList = orderService.getAllOrders().stream()
                .filter(orders -> orders.getClient() != null && orders.getClient().getId().equals(id))
                .toList();

        if (!ordersList.isEmpty()) {
            String redirectUrl= "redirect:/clients?error=has-orders";

            if (lang != null) {
                redirectUrl += "&lang=" + lang;
            }

            return redirectUrl;
        }

        clientService.deleteById(id);

        String redirectUrl = "redirect:/clients";
        if (lang != null) {
            redirectUrl += "?lang=" + lang;
        }
        return redirectUrl;
    }

    @GetMapping("/edit")
    public String editOwnProfileForm(Model model, Principal principal) {

        String currentUsername = principal.getName();

        Client client = clientService.getAll().stream()
                .filter(client1 -> client1.getEmail().equals(currentUsername)
                || client1.getName().equals(currentUsername)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Client not found: " + currentUsername));

        model.addAttribute("client", client);
        return "client/editClient";
    }

    @PostMapping("/delete")
    public String deleteOwnProfile(Principal principal,
                                   HttpServletRequest request,
                                   HttpServletResponse response,
                                   @RequestParam(required = false) String lang) {
        String currentUsername = principal.getName();

        Client client = clientService.getAll().stream()
                .filter(client1 -> client1.getEmail().equals(currentUsername)
                        || client1.getName().equals(currentUsername)).findFirst()
                .orElse(null);

        if (client != null) {
            List<Orders> ordersList = orderService.getAllOrders().stream()
                    .filter(orders -> orders.getClient() != null
                    && orders.getClient().getId().equals(client.getId()))
                    .toList();

            if (!ordersList.isEmpty()) {
                String redirectUrl = "redirect:/appliances?error=has-orders";
                if (lang != null) {
                    redirectUrl +="&lang=" + lang;
                }
                return redirectUrl;
            }

            clientService.deleteById(client.getId());

            org.springframework.security.core.Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();

            if (authentication != null) {
                new SecurityContextLogoutHandler().logout(request, response, authentication);
            }
        }

        String redirectUrl = "redirect:/appliances";
        if (lang != null) {
            redirectUrl +="?lang=" + lang;
        }
        return redirectUrl;
    }
}

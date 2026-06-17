package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/{id}/delete")
    public String deleteClient (@PathVariable Long id) {
        List<Orders> ordersList = orderService.getAllOrders().stream()
                .filter(orders -> orders.getClient().getId().equals(id)).toList();
        if (!ordersList.isEmpty()) {
            return "redirect:/clients?error=access-denied";
        }

        clientService.deleteById(id);
        return "redirect:/clients";
    }
}

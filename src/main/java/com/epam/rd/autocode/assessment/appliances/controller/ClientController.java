package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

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

    @PostMapping("/add")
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

        clientService.deleteById(id);
        return "redirect:/clients";
    }
}

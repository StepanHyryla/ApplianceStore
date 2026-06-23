package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class LoginController {

    private final ClientService clientService;

    @GetMapping("/login")
    public String loginPage() {

        return "login";
    }

    @GetMapping("/register")
    public String addClientForm(Model model) {

        model.addAttribute("client", new Client());
        return "client/newClient";



    }

    @PostMapping("/register")
    public String saveClient (@Valid @ModelAttribute("client") Client client,
                              BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "client/newClient";
        }
        clientService.save(client);
        return "redirect:/login";
    }

}

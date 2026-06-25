package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.UserRegistrationDto;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class LoginController {

    private final ClientService clientService;
    private final ModelMapper modelMapper;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String addClientForm(Model model) {
        model.addAttribute("client", new UserRegistrationDto());
        return "client/newClient";
    }

    @PostMapping("/register")
    public String saveClient(@Valid @ModelAttribute("client") UserRegistrationDto registrationDto,
                             BindingResult bindingResult,
                             @RequestParam(required = false) String lang) {

        boolean emailExists = clientService.getAll().stream()
                .anyMatch(c -> c.getEmail().equalsIgnoreCase(registrationDto.getEmail()));

        if (emailExists) {
            bindingResult.rejectValue("email", "error.email.duplicate", "Email is already registered");
        }

        if (bindingResult.hasErrors()) {
            return "client/newClient";
        }

        Client client = modelMapper.map(registrationDto, Client.class);
        clientService.save(client);

        return "redirect:/login" + (lang != null ? "?lang=" + lang : "");
    }
}
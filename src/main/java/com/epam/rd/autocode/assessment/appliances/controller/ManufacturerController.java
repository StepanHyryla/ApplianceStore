package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import lombok.RequiredArgsConstructor;;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/manufacturers")
public class ManufacturerController {

    private final ManufacturerService manufacturerService;

    @GetMapping
    public String getAllManufacturers (Model model) {

        model.addAttribute("manufacturers", manufacturerService.getAll());

        return "manufacture/manufacturers";
    }

    @GetMapping("/add")
    public String addManufacturerForm (Model model) {

        model.addAttribute("manufacturer", new Manufacturer());
        return "manufacture/newManufacturer";
    }

    @PostMapping("/add-manufacturer")
    public String saveManufacturer (@ModelAttribute Manufacturer manufacturer) {

        manufacturerService.save(manufacturer);
        return "redirect:/manufacturers";
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {

        manufacturerService.deleteById(id);
        return "redirect:/manufacturers";
    }
}

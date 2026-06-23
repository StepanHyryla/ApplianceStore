package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/manufacturers")
public class ManufacturerController {

    private final ManufacturerService manufacturerService;
    private final ApplianceService applianceService;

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
    public String saveManufacturer (@Valid @ModelAttribute("manufacturer") Manufacturer manufacturer,
                                    BindingResult bindingResult,
                                    Model model) {

        if (manufacturerService.existsByName(manufacturer.getName())) {
            bindingResult.rejectValue("name",
                    "error.manufacturer.duplicate",
                    "Manufacturer with this name already exist");
        }

        if (bindingResult.hasErrors()){
            return "manufacture/newManufacturer";
        }

        manufacturerService.save(manufacturer);
        return "redirect:/manufacturers";
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {

        Manufacturer manufacturer = manufacturerService.findById(id).orElse(null);

        if (manufacturer == null) {
            return "redirect:/manufacturers";
        }

        boolean exist = applianceService.getAll().stream().anyMatch(
                appliance -> appliance.getManufacturer() != null
                && appliance.getManufacturer().getName()
                        .equalsIgnoreCase(manufacturer.getName()));
        if (exist) {
            return "redirect:/manufacturers?error=has-appliances";
        }
        manufacturerService.deleteById(id);
        return "redirect:/manufacturers";
    }
}

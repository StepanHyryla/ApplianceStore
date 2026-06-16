package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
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
@RequestMapping("/appliances")
public class ApplianceController {

    private final ApplianceService applianceService;
    private final ManufacturerService manufacturerService;

    @GetMapping
    public String getAllAppliances (Model model) {

        model.addAttribute("appliances", applianceService.getAll());
        return "appliance/appliances";
    }

    @GetMapping("/add")
    public String addApplianceFrom(Model model) {

        model.addAttribute("appliance", new Appliance());
        model.addAttribute("categories", Category.values());
        model.addAttribute("powerTypes", PowerType.values());
        model.addAttribute("manufacturers", manufacturerService.getAll());
        return "appliance/newAppliance";
    }

    @PostMapping("/add-appliance")
    public String saveAppliance (@Valid @ModelAttribute("appliance") Appliance appliance,
                                BindingResult bindingResult,
                                Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", Category.values());
            model.addAttribute("powerTypes", PowerType.values());
            model.addAttribute("manufacturers", manufacturerService.getAll());

            return "appliance/newAppliance";
        }

        applianceService.save(appliance);
        return "redirect:/appliances";
    }

    @PostMapping("/{id}/edit")
    public String editSave (@PathVariable Long id,
                           @Valid @ModelAttribute("appliance") Appliance appliance,
                           BindingResult bindingResult,
                           Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", Category.values());
            model.addAttribute("powerTypes", PowerType.values());
            model.addAttribute("manufacturers", manufacturerService.getAll());
            return "editAppliance";
        }
        applianceService.update(id, appliance);

        return "redirect:/appliances";
    }

    @GetMapping("/{id}/delete")
    public String deleteAppliance (@PathVariable Long id) {

        applianceService.deleteById(id);
        return "redirect:/appliances";
    }
}


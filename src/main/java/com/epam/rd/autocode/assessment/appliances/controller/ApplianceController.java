package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/appliances")
public class ApplianceController {

    private final ApplianceService applianceService;
    private final ManufacturerService manufacturerService;
    private final ModelMapper modelMapper;

    @GetMapping
    public String getAllAppliances(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {

        List<Appliance> sourceList;
        if (search != null && !search.trim().isEmpty()) {
            sourceList = applianceService.getBySearch(search);
            model.addAttribute("search", search);
        } else {
            sourceList = applianceService.getAll();
        }

        List<ApplianceDto> dtoList = sourceList.stream()
                .map(appliance -> modelMapper.map(appliance, ApplianceDto.class))
                .toList();

        Pageable pageable = PageRequest.of(page, size);

        int start = Math.min((int) pageable.getOffset(), dtoList.size());
        int end = Math.min((start + pageable.getPageSize()), dtoList.size());

        List<ApplianceDto> pageContent = dtoList.subList(start, end);
        Page<ApplianceDto> appliancePage = new PageImpl<>(pageContent, pageable, dtoList.size());

        model.addAttribute("appliances", appliancePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", appliancePage.getTotalPages());
        model.addAttribute("totalItems", appliancePage.getTotalElements());

        return "appliance/appliances";
    }

    @GetMapping("/add")
    public String addApplianceFrom(Model model) {
        model.addAttribute("appliance", new ApplianceDto());
        loadFormMetadata(model);
        return "appliance/newAppliance";
    }

    @PostMapping("/add-appliance")
    public String saveAppliance(@Valid @ModelAttribute("appliance") ApplianceDto applianceDto,
                                BindingResult bindingResult,
                                @RequestParam(required = false) String lang,
                                Model model) {

        if (bindingResult.hasErrors()) {
            loadFormMetadata(model);
            return "appliance/newAppliance";
        }

        Appliance appliance = modelMapper.map(applianceDto, Appliance.class);

        if (applianceDto.getManufacturer() != null && applianceDto.getManufacturer().getId() != null) {
            manufacturerService.findById(applianceDto.getManufacturer().getId())
                    .ifPresent(appliance::setManufacturer);
        }

        applianceService.save(appliance);
        return "redirect:/appliances" + (lang != null ? "?lang=" + lang : "");
    }

    @GetMapping("/{id}/edit")
    public String addEditForm(@PathVariable Long id, Model model) {
        Appliance appliance = applianceService.findById(id).orElse(null);

        if (appliance == null) {
            return "redirect:/appliances";
        }

        ApplianceDto applianceDto = modelMapper.map(appliance, ApplianceDto.class);
        model.addAttribute("appliance", applianceDto);
        loadFormMetadata(model);

        return "appliance/editAppliance";
    }

    @PostMapping("/{id}/edit")
    public String editSave(@PathVariable Long id,
                           @Valid @ModelAttribute("appliance") ApplianceDto applianceDto,
                           BindingResult bindingResult,
                           @RequestParam(required = false) String lang,
                           Model model) {

        if (bindingResult.hasErrors()) {
            loadFormMetadata(model);
            return "appliance/editAppliance";
        }

        Appliance appliance = modelMapper.map(applianceDto, Appliance.class);

        if (applianceDto.getManufacturer() != null && applianceDto.getManufacturer().getId() != null) {
            manufacturerService.findById(applianceDto.getManufacturer().getId())
                    .ifPresent(appliance::setManufacturer);
        }

        applianceService.update(id, appliance);

        return "redirect:/appliances" + (lang != null ? "?lang=" + lang : "");
    }

    @PostMapping("/delete/{id}")
    public String deleteAppliance(@PathVariable Long id, @RequestParam(required = false) String lang) {
        applianceService.deleteById(id);
        return "redirect:/appliances" + (lang != null ? "?lang=" + lang : "");
    }

    private void loadFormMetadata(Model model) {
        model.addAttribute("categories", Category.values());
        model.addAttribute("powerTypes", PowerType.values());

        List<ManufacturerDto> manufacturers = manufacturerService.getAll().stream()
                .map(m -> modelMapper.map(m, ManufacturerDto.class))
                .toList();
        model.addAttribute("manufacturers", manufacturers);
    }
}
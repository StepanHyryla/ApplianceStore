package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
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
@RequestMapping("/manufacturers")
public class ManufacturerController {

    private final ManufacturerService manufacturerService;
    private final ApplianceService applianceService;
    private final ModelMapper modelMapper;

    @GetMapping
    public String getAllManufacturers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {

        List<ManufacturerDto> allManufacturers = manufacturerService.getAll().stream()
                .map(m -> modelMapper.map(m, ManufacturerDto.class))
                .toList();

        Pageable pageable = PageRequest.of(page, size);

        int start = Math.min((int) pageable.getOffset(), allManufacturers.size());
        int end = Math.min((start + pageable.getPageSize()), allManufacturers.size());

        List<ManufacturerDto> pageContent = allManufacturers.subList(start, end);
        Page<ManufacturerDto> manufacturerPage = new PageImpl<>(pageContent, pageable, allManufacturers.size());

        model.addAttribute("manufacturers", manufacturerPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", manufacturerPage.getTotalPages());
        model.addAttribute("totalItems", manufacturerPage.getTotalElements());

        return "manufacture/manufacturers";
    }

    @GetMapping("/add")
    public String addManufacturerForm(Model model) {
        model.addAttribute("manufacturer", new ManufacturerDto());
        return "manufacture/newManufacturer";
    }

    @PostMapping("/add-manufacturer")
    public String saveManufacturer(@Valid @ModelAttribute("manufacturer") ManufacturerDto manufacturerDto,
                                   BindingResult bindingResult,
                                   @RequestParam(required = false) String lang,
                                   Model model) {

        if (manufacturerDto.getName() != null && manufacturerService.existsByName(manufacturerDto.getName())) {
            bindingResult.rejectValue("name",
                    "error.manufacturer.duplicate",
                    "Manufacturer with this name already exists");
        }

        if (bindingResult.hasErrors()) {
            return "manufacture/newManufacturer";
        }

        Manufacturer manufacturer = modelMapper.map(manufacturerDto, Manufacturer.class);
        manufacturerService.save(manufacturer);

        return buildRedirectUrl(lang, "");
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @RequestParam(required = false) String lang) {
        Manufacturer manufacturer = manufacturerService.findById(id).orElse(null);

        if (manufacturer == null) {
            return buildRedirectUrl(lang, "");
        }

        boolean hasAppliances = applianceService.getAll().stream()
                .anyMatch(appliance -> appliance.getManufacturer() != null
                        && appliance.getManufacturer().getId().equals(id));

        if (hasAppliances) {
            return buildRedirectUrl(lang, "error=has-appliances");
        }

        manufacturerService.deleteById(id);
        return buildRedirectUrl(lang, "");
    }

    private String buildRedirectUrl(String lang, String queryParam) {
        StringBuilder url = new StringBuilder("redirect:/manufacturers");
        if (lang != null || !queryParam.isEmpty()) {
            url.append("?");
            if (!queryParam.isEmpty()) {
                url.append(queryParam);
                if (lang != null) url.append("&lang=").append(lang);
            } else {
                url.append("lang=").append(lang);
            }
        }
        return url.toString();
    }
}
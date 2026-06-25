package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.exception.ApplianceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.GlobalExceptionHandler;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ApplianceController.class)
@Import(GlobalExceptionHandler.class)
@WithMockUser(roles = "EMPLOYEE")
class ApplianceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplianceService applianceService;

    @MockBean
    private ManufacturerService manufacturerService;

    @MockBean
    private ModelMapper modelMapper;

    private Appliance appliance;
    private ApplianceDto applianceDto;
    private Manufacturer manufacturer;

    @BeforeEach
    void setUp() {
        manufacturer = new Manufacturer();
        manufacturer.setId(1L);
        manufacturer.setName("Samsung");

        appliance = new Appliance();
        appliance.setId(1L);
        appliance.setName("Fridge");
        appliance.setManufacturer(manufacturer);
        appliance.setCategory(Category.BIG);
        appliance.setModel("RF28");
        appliance.setPowerType(PowerType.AC220);
        appliance.setPower(300);
        appliance.setPrice(new java.math.BigDecimal("1000.00"));

        applianceDto = new ApplianceDto();
        applianceDto.setId(1L);
        applianceDto.setName("Fridge");
        applianceDto.setCategory(Category.BIG);
        applianceDto.setModel("RF28");
        applianceDto.setPowerType(PowerType.AC220);
        applianceDto.setPower(300);
        applianceDto.setPrice(new java.math.BigDecimal("1000.00"));

        ManufacturerDto manufacturerDto = new ManufacturerDto();
        manufacturerDto.setId(1L);
        applianceDto.setManufacturer(manufacturerDto);
    }

    @Test
    void getAllAppliances_WithoutSearch_ShouldReturnListView() throws Exception {
        List<Appliance> appliances = List.of(appliance);
        when(applianceService.getAll()).thenReturn(appliances);
        when(modelMapper.map(any(Appliance.class), eq(ApplianceDto.class))).thenReturn(applianceDto);

        mockMvc.perform(get("/appliances")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/appliances"))
                .andExpect(model().attributeExists("appliances", "currentPage", "totalPages", "totalItems"));

        verify(applianceService, times(1)).getAll();
    }

    @Test
    void getAllAppliances_WithSearch_ShouldReturnFilteredListView() throws Exception {
        String searchQuery = "fridge";
        when(applianceService.getBySearch(searchQuery)).thenReturn(List.of(appliance));
        when(modelMapper.map(any(Appliance.class), eq(ApplianceDto.class))).thenReturn(applianceDto);

        mockMvc.perform(get("/appliances").param("search", searchQuery))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/appliances"))
                .andExpect(model().attribute("search", searchQuery))
                .andExpect(model().attributeExists("appliances"));

        verify(applianceService, times(1)).getBySearch(searchQuery);
    }

    @Test
    void addApplianceForm_ShouldReturnNewApplianceViewWithMetadata() throws Exception {
        when(manufacturerService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/appliances/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeExists("appliance", "categories", "powerTypes", "manufacturers"));
    }

    @Test
    void saveAppliance_ValidDto_ShouldRedirectToAppliances() throws Exception {
        when(modelMapper.map(any(ApplianceDto.class), eq(Appliance.class))).thenReturn(appliance);
        when(manufacturerService.findById(1L)).thenReturn(Optional.of(manufacturer));

        mockMvc.perform(post("/appliances/add-appliance")
                        .with(csrf())
                        .flashAttr("appliance", applianceDto)
                        .param("lang", "uk"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances?lang=uk"));

        verify(applianceService, times(1)).save(any(Appliance.class));
    }

    @Test
    void saveAppliance_InvalidDto_ShouldReturnFormWithErrors() throws Exception {

        applianceDto.setName("");

        mockMvc.perform(post("/appliances/add-appliance")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeExists("categories", "powerTypes", "manufacturers"));

        verify(applianceService, never()).save(any());
    }

    @Test
    void addEditForm_ExistingId_ShouldReturnEditView() throws Exception {
        when(applianceService.findById(1L)).thenReturn(Optional.of(appliance));
        when(modelMapper.map(any(Appliance.class), eq(ApplianceDto.class))).thenReturn(applianceDto);

        mockMvc.perform(get("/appliances/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/editAppliance"))
                .andExpect(model().attributeExists("appliance"));
    }

    @Test
    void addEditForm_NonExistingId_ShouldTrigger404ViaGlobalHandler() throws Exception {

        when(applianceService.findById(99L)).thenThrow(new ApplianceNotFoundException("Appliance not found"));

        mockMvc.perform(get("/appliances/99/edit"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"))
                .andExpect(model().attribute("errorMessage", "Appliance not found"));
    }

    @Test
    void editSave_ValidDto_ShouldUpdateAndRedirect() throws Exception {
        when(modelMapper.map(any(ApplianceDto.class), eq(Appliance.class))).thenReturn(appliance);
        when(manufacturerService.findById(1L)).thenReturn(Optional.of(manufacturer));

        mockMvc.perform(post("/appliances/1/edit")
                        .with(csrf())
                        .flashAttr("appliance", applianceDto))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances"));

        verify(applianceService, times(1)).update(eq(1L), any(Appliance.class));
    }

    @Test
    void deleteAppliance_ShouldCallServiceAndRedirect() throws Exception {
        mockMvc.perform(post("/appliances/delete/1")
                        .with(csrf())
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances?lang=en"));

        verify(applianceService, times(1)).deleteById(1L);
    }
}
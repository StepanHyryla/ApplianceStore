package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ManufacturerController.class)
@WithMockUser
class ManufacturerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ManufacturerService manufacturerService;

    @MockBean
    private ApplianceService applianceService;

    private Manufacturer manufacturer;
    private final Long manufacturerId = 1L;

    @BeforeEach
    void setUp() {
        manufacturer = new Manufacturer();
        manufacturer.setId(manufacturerId);
        manufacturer.setName("Samsung");
    }

    @Test
    void testGetAllManufacturers() throws Exception {

        List<Manufacturer> manufacturers = List.of(manufacturer);
        when(manufacturerService.getAll()).thenReturn(manufacturers);

        mockMvc.perform(get("/manufacturers"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/manufacturers"))
                .andExpect(model().attribute("manufacturers", manufacturers));

        verify(manufacturerService, times(1)).getAll();
    }

    @Test
    void testAddManufacturerForm() throws Exception {

        mockMvc.perform(get("/manufacturers/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeExists("manufacturer"));
    }

    @Test
    void testSaveManufacturer_WithValidAndNewName_RedirectsToManufacturers() throws Exception {

        when(manufacturerService.existsByName("Samsung")).thenReturn(false);

        mockMvc.perform(post("/manufacturers/add-manufacturer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "Samsung"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers"));

        verify(manufacturerService, times(1)).save(any(Manufacturer.class));
    }

    @Test
    void testSaveManufacturer_WithDuplicateName_ReturnsFormWithErrors() throws Exception {

        when(manufacturerService.existsByName("Samsung")).thenReturn(true);

        mockMvc.perform(post("/manufacturers/add-manufacturer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "Samsung"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeHasFieldErrors("manufacturer", "name"));

        verify(manufacturerService, never()).save(any(Manufacturer.class));
    }

    @Test
    void testSaveManufacturer_WithInvalidData_ReturnsForm() throws Exception {

        mockMvc.perform(post("/manufacturers/add-manufacturer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"));

        verify(manufacturerService, never()).save(any(Manufacturer.class));
    }

    @Test
    void testDelete_WhenManufacturerDoesNotExist_RedirectsImmediately() throws Exception {

        when(manufacturerService.findById(manufacturerId)).thenReturn(Optional.empty());

        mockMvc.perform(get("/manufacturers/{id}/delete", manufacturerId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers"));

        verify(manufacturerService, never()).deleteById(anyLong());
    }

    @Test
    void testDelete_WhenManufacturerHasNoAppliances_DeletesAndRedirects() throws Exception {

        when(manufacturerService.findById(manufacturerId)).thenReturn(Optional.of(manufacturer));
        when(applianceService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/manufacturers/{id}/delete", manufacturerId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers"));

        verify(manufacturerService, times(1)).deleteById(manufacturerId);
    }

    @Test
    void testDelete_WhenManufacturerHasAppliances_RedirectsWithError() throws Exception {

        when(manufacturerService.findById(manufacturerId)).thenReturn(Optional.of(manufacturer));

        Appliance linkedAppliance = new Appliance();
        linkedAppliance.setManufacturer(manufacturer); // Прив'язуємо техніку до нашого виробника
        when(applianceService.getAll()).thenReturn(List.of(linkedAppliance));

        mockMvc.perform(get("/manufacturers/{id}/delete", manufacturerId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers?error=has-appliances"));

        verify(manufacturerService, never()).deleteById(anyLong());
    }
}
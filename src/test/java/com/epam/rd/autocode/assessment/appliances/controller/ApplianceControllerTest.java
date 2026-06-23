package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ApplianceController.class)
@WithMockUser(roles = "EMPLOYEE")
class ApplianceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplianceService applianceService;

    @MockBean
    private ManufacturerService manufacturerService;

    private Appliance appliance;
    private final Long applianceId = 1L;

    @BeforeEach
    void setUp() {
        appliance = new Appliance();
        appliance.setId(applianceId);
        appliance.setName("Toaster");
        appliance.setModel("T-100");
    }

    @Test
    void testAddApplianceForm_ReturnsNewApplianceViewWithAttributes() throws Exception {

        when(manufacturerService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/appliances/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeExists("appliance", "categories", "powerTypes", "manufacturers"))
                .andExpect(model().attribute("categories", Category.values()))
                .andExpect(model().attribute("powerTypes", PowerType.values()));

        verify(manufacturerService, times(1)).getAll();
    }

    @Test
    void testSaveAppliance_WithInvalidData_ReturnsFormWithErrors() throws Exception {

        mockMvc.perform(post("/appliances/add-appliance")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "")) // Пусте ім'я для виклика помилки валідації
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeExists("categories", "powerTypes", "manufacturers"));

        verify(applianceService, never()).save(any(Appliance.class));
    }

    @Test
    void testAddEditForm_WhenApplianceExists_ReturnsEditView() throws Exception {

        when(applianceService.findById(applianceId)).thenReturn(Optional.of(appliance));
        when(manufacturerService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/appliances/{id}/edit", applianceId))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/editAppliance"))
                .andExpect(model().attribute("appliance", appliance))
                .andExpect(model().attributeExists("categories", "powerTypes", "manufacturers"));

        verify(applianceService, times(1)).findById(applianceId);
    }

    @Test
    void testEditSave_WithInvalidData_ReturnsEditFormWithErrors() throws Exception {

        mockMvc.perform(post("/appliances/{id}/edit", applianceId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "")) // Валідація не проходить
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/editAppliance"))
                .andExpect(model().attributeExists("categories", "powerTypes", "manufacturers"));

        verify(applianceService, never()).update(anyLong(), any(Appliance.class));
    }

    @Test
    void testDeleteAppliance_RedirectsToAppliances() throws Exception {

        mockMvc.perform(post("/appliances/delete/{id}", applianceId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances"));

        verify(applianceService, times(1)).deleteById(applianceId);
    }
}
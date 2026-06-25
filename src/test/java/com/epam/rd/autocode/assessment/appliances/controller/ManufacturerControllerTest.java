package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ManufacturerController.class)
@WithMockUser
class ManufacturerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ManufacturerService manufacturerService;

    @MockBean
    private ApplianceService applianceService;

    @MockBean
    private ModelMapper modelMapper;

    private Manufacturer manufacturer;
    private ManufacturerDto manufacturerDto;

    @BeforeEach
    void setUp() {
        manufacturer = new Manufacturer();
        manufacturer.setId(1L);
        manufacturer.setName("LG");

        manufacturerDto = new ManufacturerDto();
        manufacturerDto.setId(1L);
        manufacturerDto.setName("LG");
    }

    @Test
    void getAllManufacturers_ShouldReturnListViewWithPagination() throws Exception {
        when(manufacturerService.getAll()).thenReturn(List.of(manufacturer));
        when(modelMapper.map(any(Manufacturer.class), eq(ManufacturerDto.class))).thenReturn(manufacturerDto);

        mockMvc.perform(get("/manufacturers")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/manufacturers"))
                .andExpect(model().attributeExists("manufacturers", "currentPage", "totalPages", "totalItems"))
                .andExpect(model().attribute("currentPage", 0))
                .andExpect(model().attribute("totalItems", 1L));

        verify(manufacturerService, times(1)).getAll();
    }

    @Test
    void addManufacturerForm_ShouldReturnNewManufacturerView() throws Exception {
        mockMvc.perform(get("/manufacturers/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeExists("manufacturer"));
    }

    @Test
    void saveManufacturer_ValidDto_ShouldRedirectToManufacturers() throws Exception {
        when(manufacturerService.existsByName("LG")).thenReturn(false);
        when(modelMapper.map(any(ManufacturerDto.class), eq(Manufacturer.class))).thenReturn(manufacturer);

        mockMvc.perform(post("/manufacturers/add-manufacturer")
                        .with(csrf())
                        .flashAttr("manufacturer", manufacturerDto)
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers?lang=en"));

        verify(manufacturerService, times(1)).save(any(Manufacturer.class));
    }

    @Test
    void saveManufacturer_DuplicateName_ShouldReturnFormWithErrors() throws Exception {
        when(manufacturerService.existsByName("LG")).thenReturn(true);

        mockMvc.perform(post("/manufacturers/add-manufacturer")
                        .with(csrf())
                        .flashAttr("manufacturer", manufacturerDto))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeHasFieldErrors("manufacturer", "name"));

        verify(manufacturerService, never()).save(any());
    }

    @Test
    void saveManufacturer_InvalidBindingResult_ShouldReturnFormWithErrors() throws Exception {
        mockMvc.perform(post("/manufacturers/add-manufacturer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"));

        verify(manufacturerService, never()).save(any());
    }

    @Test
    void delete_ManufacturerNotFound_ShouldRedirectWithoutAction() throws Exception {
        when(manufacturerService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/manufacturers/1/delete")
                        .param("lang", "uk"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers?lang=uk"));

        verify(manufacturerService, never()).deleteById(anyLong());
    }

    @Test
    void delete_NoAppliances_ShouldDeleteAndRedirect() throws Exception {
        when(manufacturerService.findById(1L)).thenReturn(Optional.of(manufacturer));
        when(applianceService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/manufacturers/1/delete")
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers?lang=en"));

        verify(manufacturerService, times(1)).deleteById(1L);
    }

    @Test
    void delete_WithAppliances_ShouldRedirectWithErrorParam() throws Exception {
        when(manufacturerService.findById(1L)).thenReturn(Optional.of(manufacturer));

        com.epam.rd.autocode.assessment.appliances.model.Appliance appliance =
                new com.epam.rd.autocode.assessment.appliances.model.Appliance();
        appliance.setManufacturer(manufacturer);

        when(applianceService.getAll()).thenReturn(List.of(appliance));

        mockMvc.perform(get("/manufacturers/1/delete")
                        .param("lang", "en"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers?error=has-appliances&lang=en"));

        verify(manufacturerService, never()).deleteById(anyLong());
    }
}
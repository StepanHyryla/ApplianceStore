package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplianceServiceImplTest {

    @Mock
    private ApplianceRepository applianceRepository;

    @InjectMocks
    private ApplianceServiceImpl applianceService;

    private Appliance appliance;
    private final Long applianceId = 1L;

    @BeforeEach
    void setUp() {

        appliance = new Appliance();
        appliance.setId(applianceId);
        appliance.setName("Refrigerator");
        appliance.setModel("Cool-2");
        appliance.setPower(300);

        Manufacturer manufacturer = new Manufacturer();
        manufacturer.setName("Bosch");
        appliance.setManufacturer(manufacturer);
    }

    @Test
    void getGetAll_ReturnsList() {

        List<Appliance> appliances = List.of(appliance);
        when(applianceRepository.findAll()).thenReturn(appliances);

        List<Appliance> result = applianceService.getAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Refrigerator", result.get(0).getName());
        verify(applianceRepository, times(1)).findAll();
    }

    @Test
    void testGetAllWithPageable_ReturnsPage() {

        Pageable pageable = PageRequest.of(0, 10);
        Page<Appliance> appliancePage = new PageImpl<>(List.of(appliance));
        when(applianceRepository.findAll(pageable)).thenReturn(appliancePage);

        Page<Appliance> result = applianceService.getAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Refrigerator", result.getContent().get(0).getName());
        verify(applianceRepository, times(1)).findAll(pageable);
    }

    @Test
    void testFindById_WhenIdExists_ReturnsOptionalWithAppliance() {

        when(applianceRepository.findById(applianceId)).thenReturn(Optional.of(appliance));

        Optional<Appliance> result = applianceService.findById(applianceId);

        assertTrue(result.isPresent());
        assertEquals("Refrigerator", result.get().getName());
        verify(applianceRepository, times(1)).findById(applianceId);
    }

    @Test
    void testFindById_WhenIdDoesNotExist_ReturnsEmptyOptional() {

        when(applianceRepository.findById(applianceId)).thenReturn(Optional.empty());

        Optional<Appliance> result = applianceService.findById(applianceId);

        assertTrue(result.isEmpty());
        verify(applianceRepository, times(1)).findById(applianceId);
    }

    @Test
    void testSave_ReturnsSavedAppliance() {

        when(applianceRepository.save(any(Appliance.class))).thenReturn(appliance);

        Appliance savedAppliance = applianceService.save(new Appliance());

        assertNotNull(savedAppliance);
        assertEquals(applianceId, savedAppliance.getId());
        verify(applianceRepository, times(1)).save(any(Appliance.class));
    }

    @Test
    void testUpdate_WhenApplianceExists_UpdatesFieldsAndSaves() {

        Appliance existingAppliance = new Appliance();
        existingAppliance.setId(applianceId);
        existingAppliance.setName("Old Name");

        Appliance updatedInfo = new Appliance();
        updatedInfo.setName("New Name");
        updatedInfo.setModel("New Model");
        updatedInfo.setPower(500);

        when(applianceRepository.findById(applianceId)).thenReturn(Optional.of(existingAppliance));
        when(applianceRepository.save(existingAppliance)).thenReturn(existingAppliance);

        applianceService.update(applianceId, updatedInfo);

        assertEquals("New Name", existingAppliance.getName());
        assertEquals("New Model", existingAppliance.getModel());
        assertEquals(500, existingAppliance.getPower());
        verify(applianceRepository, times(1)).findById(applianceId);
        verify(applianceRepository, times(1)).save(existingAppliance);
    }

    @Test
    void testUpdate_WhenApplianceDoesNotExist_ThrowsNoSuchElementException() {

        when(applianceRepository.findById(applianceId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> {
            applianceService.update(applianceId, new Appliance());
        });
        verify(applianceRepository, times(1)).findById(applianceId);
        verify(applianceRepository, never()).save(any(Appliance.class));
    }

    @Test
    void testDeleteById_CallsRepositoryDelete() {

        applianceService.deleteById(applianceId);

        verify(applianceRepository, times(1)).deleteById(applianceId);
    }

    @Test
    void testGetBySearch_WhenQueryIsValid_ReturnsFilteredList() {

        String searchQuery = "Samsung";
        List<Appliance> filteredList = List.of(appliance);
        when(applianceRepository.findByNameContainingIgnoreCaseOrManufacturerNameContainingIgnoreCase(searchQuery, searchQuery))
                .thenReturn(filteredList);

        List<Appliance> result = applianceService.getBySearch(searchQuery);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(applianceRepository, times(1))
                .findByNameContainingIgnoreCaseOrManufacturerNameContainingIgnoreCase(searchQuery, searchQuery);
        verify(applianceRepository, never()).findAll();
    }

    @Test
    void testGetBySearch_WhenQueryIsEmpty_ReturnsAllAppliances() {

        when(applianceRepository.findAll()).thenReturn(List.of(appliance));

        List<Appliance> resultNull = applianceService.getBySearch(null);
        List<Appliance> resultEmpty = applianceService.getBySearch("   ");

        assertEquals(1, resultNull.size());
        assertEquals(1, resultEmpty.size());
        verify(applianceRepository, times(2)).findAll();
        verify(applianceRepository, never())
                .findByNameContainingIgnoreCaseOrManufacturerNameContainingIgnoreCase(anyString(), anyString());
    }
}
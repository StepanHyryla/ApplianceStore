package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManufacturerServiceImplTest {

    @Mock
    private ManufacturerRepository manufacturerRepository;

    @InjectMocks
    private ManufacturerServiceImpl manufacturerService;

    private Manufacturer manufacturer;
    private final Long manufacturerId = 1L;
    private final String manufacturerName = "Samsung";

    @BeforeEach
    void setUp() {
        manufacturer = new Manufacturer();
        manufacturer.setId(manufacturerId);
        manufacturer.setName(manufacturerName);
    }

    @Test
    void testGetAll_ReturnsList() {

        List<Manufacturer> manufacturers = List.of(manufacturer);
        when(manufacturerRepository.findAll()).thenReturn(manufacturers);

        List<Manufacturer> result = manufacturerService.getAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(manufacturerName, result.get(0).getName());
        verify(manufacturerRepository, times(1)).findAll();
    }

    @Test
    void testFindById_WhenIdExists_ReturnsOptionalWithManufacturer() {

        when(manufacturerRepository.findById(manufacturerId)).thenReturn(Optional.of(manufacturer));

        Optional<Manufacturer> result = manufacturerService.findById(manufacturerId);

        assertTrue(result.isPresent());
        assertEquals(manufacturerName, result.get().getName());
        verify(manufacturerRepository, times(1)).findById(manufacturerId);
    }

    @Test
    void testFindById_WhenIdDoesNotExist_ReturnsEmptyOptional() {

        when(manufacturerRepository.findById(manufacturerId)).thenReturn(Optional.empty());

        Optional<Manufacturer> result = manufacturerService.findById(manufacturerId);

        assertTrue(result.isEmpty());
        verify(manufacturerRepository, times(1)).findById(manufacturerId);
    }

    @Test
    void testSave_ReturnsSavedManufacturer() {

        when(manufacturerRepository.save(any(Manufacturer.class))).thenReturn(manufacturer);

        Manufacturer savedManufacturer = manufacturerService.save(new Manufacturer());

        assertNotNull(savedManufacturer);
        assertEquals(manufacturerId, savedManufacturer.getId());
        assertEquals(manufacturerName, savedManufacturer.getName());
        verify(manufacturerRepository, times(1)).save(any(Manufacturer.class));
    }

    @Test
    void testExistsByName_WhenExists_ReturnsTrue() {

        when(manufacturerRepository.existsByNameIgnoreCase(manufacturerName)).thenReturn(true);

        boolean exists = manufacturerService.existsByName(manufacturerName);

        assertTrue(exists);
        verify(manufacturerRepository, times(1)).existsByNameIgnoreCase(manufacturerName);
    }

    @Test
    void testExistsByName_WhenDoesNotExist_ReturnsFalse() {

        String nonExistentName = "UnknownBrand";
        when(manufacturerRepository.existsByNameIgnoreCase(nonExistentName)).thenReturn(false);

        boolean exists = manufacturerService.existsByName(nonExistentName);

        assertFalse(exists); // або assertFalse(exists);
        verify(manufacturerRepository, times(1)).existsByNameIgnoreCase(nonExistentName);
    }

    @Test
    void testDeleteById_CallsRepositoryDelete() {

        manufacturerService.deleteById(manufacturerId);

        verify(manufacturerRepository, times(1)).deleteById(manufacturerId);
    }
}
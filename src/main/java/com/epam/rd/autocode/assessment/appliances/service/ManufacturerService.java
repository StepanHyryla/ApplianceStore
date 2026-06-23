package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public interface ManufacturerService {

    List<Manufacturer> getAll();

    Optional<Manufacturer> findById(Long id);

    Manufacturer save(Manufacturer manufacturer);

    boolean existsByName(String name);

    void deleteById(Long id);
}

package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public interface ApplianceService {


    List<Appliance> getAll();

    Page<Appliance> getAll(Pageable pageable);

    Optional<Appliance> findById(Long id);

    Appliance save(Appliance appliance);

    void deleteById(Long id);

    void update(Long id, Appliance appliance);

}

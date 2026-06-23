package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ApplianceServiceImpl implements ApplianceService {

    private final ApplianceRepository applianceRepository;
    @Override
    public List<Appliance> getAll() {
        return applianceRepository.findAll();
    }

    @Override
    public Page<Appliance> getAll(Pageable pageable) {
        return applianceRepository.findAll(pageable);
    }

    @Override
    public Optional<Appliance> findById(Long id) {
        return applianceRepository.findById(id);
    }

    @Override
    public Appliance save(Appliance appliance) {
        return applianceRepository.save(appliance);
    }

    @Override
    public void update(Long id, Appliance appliance) {

        Appliance existing = applianceRepository.findById(id).orElseThrow();

        existing.setName(appliance.getName());
        existing.setCategory(appliance.getCategory());
        existing.setModel(appliance.getModel());
        existing.setManufacturer(appliance.getManufacturer());
        existing.setPowerType(appliance.getPowerType());
        existing.setCharacteristic(appliance.getCharacteristic());
        existing.setDescription(appliance.getDescription());
        existing.setPower(appliance.getPower());

        applianceRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        applianceRepository.deleteById(id);
    }

    @Override
    public List<Appliance> getBySearch(String search) {

        if (search != null && !search.trim().isEmpty()) {
            return applianceRepository
                    .findByNameContainingIgnoreCaseOrManufacturerNameContainingIgnoreCase(search, search);
        }
        return applianceRepository.findAll();
    }


}

package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ApplianceDto {
    private Long id;

    @NotBlank(message = "{validation.name.notblank}")
    private String name;

    @NotNull(message = "{validation.category.notnull}")
    private Category category;

    @NotBlank(message = "{validation.model.notblank}")
    private String model;


    private ManufacturerDto manufacturer;

    @NotNull(message = "{validation.powertype.notnull}")
    private PowerType powerType;

    private String characteristic;
    private String description;

    @NotNull(message = "{validation.power.notnull}")
    @Positive(message = "{validation.power.positive}")
    private Integer power;

    @NotNull(message = "{validation.price.notnull}")
    @Positive(message = "{validation.price.positive}")
    private BigDecimal price;
}
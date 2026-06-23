package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Entity
@Table(name = "appliance")
@Getter
@Setter
@ToString
public class Appliance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @Enumerated(EnumType.STRING)
    private Category category;

    @NotBlank
    private String model;

    @ManyToOne
    @JoinColumn
    private Manufacturer manufacturer;

    @Enumerated(EnumType.STRING)
    private PowerType powerType;

    private String characteristic;

    private String description;

    @NotNull
    @Positive
    private Integer power;

    @NotNull
    @Positive
    private BigDecimal price;

    public Appliance() {}

    public Appliance(Long id,
                     String name,
                     Category category,
                     String model,
                     Manufacturer manufacturer,
                     PowerType powerType,
                     String characteristic,
                     String description,
                     Integer power,
                     BigDecimal price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.model = model;
        this.manufacturer = manufacturer;
        this.powerType = powerType;
        this.characteristic = characteristic;
        this.description = description;
        this.power = power;
        this.price = price;
    }
}

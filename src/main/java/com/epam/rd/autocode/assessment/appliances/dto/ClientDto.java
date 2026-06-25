package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class ClientDto {
    private Long id;

    @NotBlank(message = "{validation.name.notblank}")
    private String name;

    @NotBlank(message = "{validation.email.notblank}")
    @Email(message = "{validation.email.invalid}")
    private String email;

    @NotBlank(message = "{validation.password.notblank}")
    private String password;

    @NotBlank(message = "{validation.card.notblank}")
    private String card;
}
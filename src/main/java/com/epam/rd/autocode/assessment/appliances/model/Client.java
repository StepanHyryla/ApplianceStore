package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "client")
public class Client extends User{

    @NotBlank
    private String card;

    public Client() {
        super();
    }

    public Client(Long id, String name, String email, String password, String card) {
        super(id, name, email, password);
        this.card = card;
    }

    @Override
    public String toString() {
        return super.getName() + " email: " + super.getEmail();
    }
}

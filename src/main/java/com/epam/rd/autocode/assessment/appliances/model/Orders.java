package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Set;

@Entity
@Getter
@Setter
@Table(name = "orders")
public class Orders {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id", referencedColumnName = "id", insertable = true)
    private Employee employee;

    @ManyToOne
    @JoinColumn(name = "client_id", referencedColumnName = "id", insertable = true)
    private Client client;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Set<OrderRow> orderRowSet;

    private Boolean approved = false;

    public Orders() {}

    public Orders(Long id, Employee employee, Client client, Set<OrderRow> orderRowSet, Boolean approved) {
        this.id = id;
        this.employee = employee;
        this.client = client;
        this.orderRowSet = orderRowSet;
        this.approved = approved;
    }

    public BigDecimal getAmount() {

        if (orderRowSet == null) {
            return BigDecimal.ZERO;
        }
        return orderRowSet.stream()
                .map(OrderRow::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

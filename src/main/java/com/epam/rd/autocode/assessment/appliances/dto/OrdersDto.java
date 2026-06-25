package com.epam.rd.autocode.assessment.appliances.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Set;

@Data
public class OrdersDto {
    private Long id;
    private EmployeeDto employee;
    private ClientDto client;
    private Set<OrderRowDto> orderRowSet;
    private Boolean approved;
    private BigDecimal amount;
}
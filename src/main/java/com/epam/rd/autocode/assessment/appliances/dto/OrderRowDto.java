package com.epam.rd.autocode.assessment.appliances.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderRowDto {
    private Long id;
    private ApplianceDto appliance;
    private Long number;
    private BigDecimal amount;
}
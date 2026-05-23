package com.example.assetmp.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class MonthlyTotal {
    private String label;
    private BigDecimal totalAmount;
}

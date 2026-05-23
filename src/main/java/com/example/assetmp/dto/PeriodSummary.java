package com.example.assetmp.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PeriodSummary {
    private String label;
    private String category;
    private BigDecimal totalAmount;
}

package com.example.assetmp.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CategorySummary {
    private String category;
    private BigDecimal totalAmount;
}

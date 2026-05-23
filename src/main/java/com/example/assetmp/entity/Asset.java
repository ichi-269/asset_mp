package com.example.assetmp.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Asset {
    private Long id;
    private Long userId;
    private BigDecimal amount;
    private String category;
    private LocalDate recordedDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

package com.example.assetmp.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AssetForm {

    @NotNull
    @DecimalMin("0")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal amount;

    @NotBlank
    private String category;

    @NotBlank
    @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$")
    private String recordedMonth;
}

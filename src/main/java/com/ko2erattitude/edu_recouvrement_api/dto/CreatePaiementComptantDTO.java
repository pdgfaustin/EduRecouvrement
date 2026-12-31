package com.ko2erattitude.edu_recouvrement_api.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record CreatePaiementComptantDTO(

        @NotNull
        UUID idCreance,

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 17, fraction = 2)
        BigDecimal montantPaye,

        @NotBlank
        @Pattern(regexp = "(?i)^(USD|CDF)$")
        String devise,

        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9._:-]{1,150}$")
        String cleIdempotence
) {
}
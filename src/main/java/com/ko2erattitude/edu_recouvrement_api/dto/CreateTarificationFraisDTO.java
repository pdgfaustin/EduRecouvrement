package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.PeriodiciteFrais;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateTarificationFraisDTO(

        @NotNull
        UUID idFrais,

        @NotNull
        UUID idAnneeAcademique,

        @NotNull
        UUID idNiveau,

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 17, fraction = 2)
        BigDecimal montantPrevu,

        @NotBlank
        @Pattern(regexp = "(?i)^(USD|CDF)$")
        String devise,

        @NotNull
        PeriodiciteFrais periodicite
) {
}
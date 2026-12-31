package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.TypeCompteEncaissement;

import jakarta.validation.constraints.*;

public record CreateCompteEncaissementDTO(

        @NotNull
        TypeCompteEncaissement typeCompte,

        @NotBlank
        @Size(max = 100)
        String nomPrestataire,

        @NotBlank
        @Size(max = 150)
        String intituleCompte,

        @NotBlank
        @Size(max = 100)
        String referenceCompte,

        @Size(max = 100)
        String codeMarchand,

        @NotBlank
        @Pattern(regexp = "(?i)^(USD|CDF)$")
        String devise
) {
}
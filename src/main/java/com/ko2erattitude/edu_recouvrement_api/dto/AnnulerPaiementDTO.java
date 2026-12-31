package com.ko2erattitude.edu_recouvrement_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnnulerPaiementDTO(

        @NotBlank
        @Size(max = 500)
        String motifAnnulation
) {
}
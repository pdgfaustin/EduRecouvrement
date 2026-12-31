package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.StatutInscription;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ModifierStatutInscriptionDTO(

        @NotNull
        StatutInscription statutInscription,
        
        @NotBlank
        @Size(max = 500)
        String motif
) {
}
package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.StatutInscription;
import jakarta.validation.constraints.NotNull;

public record ModifierStatutInscriptionDTO(

        @NotNull
        StatutInscription statutInscription
) {
}
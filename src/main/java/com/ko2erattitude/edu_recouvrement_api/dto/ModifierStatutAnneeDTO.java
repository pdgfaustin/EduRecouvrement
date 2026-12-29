package com.ko2erattitude.edu_recouvrement_api.dto;
import com.ko2erattitude.edu_recouvrement_api.enums.StatutAnnee;

import jakarta.validation.constraints.NotNull;

public record ModifierStatutAnneeDTO(

        @NotNull
        StatutAnnee statutAnnee

) {}
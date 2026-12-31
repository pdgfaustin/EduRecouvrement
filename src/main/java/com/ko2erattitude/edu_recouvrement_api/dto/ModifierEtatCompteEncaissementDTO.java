package com.ko2erattitude.edu_recouvrement_api.dto;

import jakarta.validation.constraints.NotNull;

public record ModifierEtatCompteEncaissementDTO(

        @NotNull
        Boolean actif
) {
}
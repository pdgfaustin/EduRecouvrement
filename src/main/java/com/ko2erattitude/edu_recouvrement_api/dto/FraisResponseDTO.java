package com.ko2erattitude.edu_recouvrement_api.dto;

import java.util.UUID;

public record FraisResponseDTO(

        UUID idFrais,
        UUID idEtablissement,
        String codeFrais,
        String libelleFrais,
        String description,
        boolean actif
) {
}
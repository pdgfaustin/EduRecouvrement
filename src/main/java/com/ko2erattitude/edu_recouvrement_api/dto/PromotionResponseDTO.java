package com.ko2erattitude.edu_recouvrement_api.dto;

import java.util.UUID;

public record PromotionResponseDTO(

        UUID idPromotion,
        UUID idEtablissement,
        UUID idNiveau,
        String codeNiveau,
        String libelleNiveau,
        String codePromotion,
        String libellePromotion,
        boolean actif
) {
}
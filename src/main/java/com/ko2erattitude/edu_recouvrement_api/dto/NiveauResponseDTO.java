package com.ko2erattitude.edu_recouvrement_api.dto;

import java.util.UUID;

public record NiveauResponseDTO(

        UUID idNiveau,
        UUID idEtablissement,
        String codeNiveau,
        String libelleNiveau,
        Integer ordreNiveau,
        boolean actif
) {
}
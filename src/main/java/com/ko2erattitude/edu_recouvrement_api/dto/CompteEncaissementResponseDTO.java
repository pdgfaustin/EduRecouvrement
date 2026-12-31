package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.TypeCompteEncaissement;

import java.util.UUID;

public record CompteEncaissementResponseDTO(

        UUID idCompteEncaissement,
        UUID idEtablissement,
        TypeCompteEncaissement typeCompte,
        String nomPrestataire,
        String intituleCompte,
        String referenceCompte,
        String codeMarchand,
        String devise,
        boolean actif
) {
}
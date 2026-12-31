package com.ko2erattitude.edu_recouvrement_api.dto;

public record EnregistrementPaiementResponseDTO(

        boolean dejaEnregistre,
        PaiementResponseDTO paiement
) {
}
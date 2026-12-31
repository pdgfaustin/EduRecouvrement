package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.TypeEvenementRegularisation;

import java.time.Instant;
import java.util.UUID;

public record HistoriqueRegularisationResponseDTO(

        UUID idHistoriqueRegularisation,
        UUID idInscription,
        UUID idCreance,
        UUID idUtilisateur,

        TypeEvenementRegularisation typeEvenement,

        String ancienStatut,
        String nouveauStatut,
        String motif,

        Instant dateEvenement
) {
}
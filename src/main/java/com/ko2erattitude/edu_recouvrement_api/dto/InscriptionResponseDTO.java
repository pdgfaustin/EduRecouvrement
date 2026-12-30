package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.StatutInscription;

import java.time.LocalDate;
import java.util.UUID;

public record InscriptionResponseDTO(

        UUID idInscription,
        UUID idEtablissement,

        UUID idApprenant,
        String matricule,
        String nom,
        String postnom,
        String prenom,

        UUID idAnneeAcademique,
        String libelleAnnee,

        UUID idPromotion,
        String codePromotion,
        String libellePromotion,

        UUID idNiveau,
        String codeNiveau,

        LocalDate dateInscription,
        StatutInscription statutInscription
) {
}
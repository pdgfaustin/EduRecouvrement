package com.ko2erattitude.edu_recouvrement_api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreanceEnRetardDTO(

        UUID idCreance,
        UUID idInscription,
        UUID idApprenant,

        String matricule,
        String nom,
        String postnom,
        String prenom,

        UUID idPromotion,
        String libellePromotion,

        UUID idFrais,
        String libelleFrais,

        String periode,
        String devise,

        BigDecimal montantPrevu,
        BigDecimal montantPaye,
        BigDecimal resteAPayer,

        LocalDate dateEcheance,
        int joursRetard

) {
}
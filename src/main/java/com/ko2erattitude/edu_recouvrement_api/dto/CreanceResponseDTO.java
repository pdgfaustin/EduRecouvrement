package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.StatutCreance;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CreanceResponseDTO(

        UUID idCreance,
        UUID idInscription,
        UUID idTarificationFrais,

        String codeFrais,
        String libelleFrais,
        String periode,

        BigDecimal montantPrevu,
        BigDecimal montantPaye,
        BigDecimal resteAPayer,

        String devise,
        LocalDate dateEcheance,
        Instant dateCreation,

        StatutCreance statutCreance,
        String etatFinancier,
        boolean enRetard
) {
}
package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.StatutRapprochement;

import java.math.BigDecimal;
import java.util.UUID;

public record RapprochementTransactionResponseDTO(

        boolean dejaEnregistre,

        UUID idTransactionExterne,

        BigDecimal montantImputable,
        BigDecimal montantImpute,
        BigDecimal resteAImputer,

        StatutRapprochement statutRapprochement,

        PaiementResponseDTO paiement
) {
}
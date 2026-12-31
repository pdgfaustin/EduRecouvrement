package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaiementResponseDTO(

        UUID idPaiement,
        UUID idCreance,
        UUID idUtilisateur,
        
        UUID idTransactionExterne,
        String transactionId,
        
        String referencePaiement,
        BigDecimal montantPaye,
        String devise,

        ModePaiement modePaiement,
        OriginePaiement originePaiement,
        StatutPaiement statutPaiement,

        Instant datePaiement,
        Instant dateEnregistrement,

        BigDecimal montantTotalPayeCreance,
        BigDecimal resteAPayerCreance,
        Instant dateAnnulation,
        String motifAnnulation,
        UUID idUtilisateurAnnulation
) {
}
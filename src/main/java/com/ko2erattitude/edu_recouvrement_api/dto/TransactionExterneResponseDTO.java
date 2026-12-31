package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionExterneResponseDTO(

        UUID idTransactionExterne,
        UUID idEtablissement,
        UUID idCompteEncaissement,

        String nomPrestataire,
        TypeCompteEncaissement typeCompte,

        String transactionId,
        String referenceExterne,
        String referenceCreance,
        String referenceApprenant,

        BigDecimal montantTransaction,
        BigDecimal fraisTransaction,
        BigDecimal montantNetRegle,

        String devise,
        String nomPayeur,
        String telephonePayeur,

        StatutTransaction statutTransaction,
        StatutRapprochement statutRapprochement,

        Instant dateTransaction,
        Instant dateReception,
        Instant dateConfirmation,

        OrigineTransaction origineReception,
        OrigineTransaction origineConfirmation,

        UUID idUtilisateurReception,
        UUID idUtilisateurConfirmation,
        String referenceConfirmation,
        PolitiqueCommission politiqueCommission,
        BigDecimal montantImputable,
        UUID idUtilisateurPolitiqueCommission,
        Instant dateDefinitionPolitique
) {
}
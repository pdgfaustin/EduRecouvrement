package com.ko2erattitude.edu_recouvrement_api.dto;

public record EnregistrementTransactionResponseDTO(

        boolean dejaEnregistree,
        TransactionExterneResponseDTO transaction
) {
}
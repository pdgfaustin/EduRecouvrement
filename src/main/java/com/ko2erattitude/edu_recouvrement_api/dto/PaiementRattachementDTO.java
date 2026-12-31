package com.ko2erattitude.edu_recouvrement_api.dto;

import java.util.UUID;

public record PaiementRattachementDTO(

        UUID idCreance,
        UUID idTransactionExterne
) {
}
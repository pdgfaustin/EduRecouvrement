package com.ko2erattitude.edu_recouvrement_api.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CreateTransactionExterneDTO(

        @NotNull
        UUID idCompteEncaissement,

        @NotBlank
        @Size(max = 150)
        String transactionId,

        @Size(max = 150)
        String referenceExterne,

        @Size(max = 150)
        String referenceCreance,

        @Size(max = 150)
        String referenceApprenant,

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 17, fraction = 2)
        BigDecimal montantTransaction,

        @NotBlank
        @Pattern(regexp = "(?i)^(USD|CDF)$")
        String devise,

        @Size(max = 150)
        String nomPayeur,

        @Size(max = 30)
        String telephonePayeur,

        @NotNull
        @PastOrPresent
        Instant dateTransaction
) {
}
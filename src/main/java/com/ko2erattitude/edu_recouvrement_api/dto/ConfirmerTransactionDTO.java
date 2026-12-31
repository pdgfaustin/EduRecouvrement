package com.ko2erattitude.edu_recouvrement_api.dto;

import jakarta.validation.constraints.*;

import com.ko2erattitude.edu_recouvrement_api.enums.PolitiqueCommission;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

import java.math.BigDecimal;

public record ConfirmerTransactionDTO(

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 17, fraction = 2)
        BigDecimal fraisTransaction,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 17, fraction = 2)
        BigDecimal montantNetRegle,

        @NotBlank
        @Size(max = 200)
        String referenceConfirmation,

        @NotNull
        PolitiqueCommission politiqueCommission
) {
}
package com.ko2erattitude.edu_recouvrement_api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LigneEncaissementDTO(

        LocalDate datePeriode,

        String devise,
        String modePaiement,

        long nombreOperations,

        BigDecimal montantBrut,
        BigDecimal montantCommissions,
        BigDecimal montantNet

) {
}
package com.ko2erattitude.edu_recouvrement_api.dto;

import java.math.BigDecimal;

public record SoldeDeviseDTO(
        String devise,
        BigDecimal montantPrevu,
        BigDecimal montantPaye,
        BigDecimal resteAPayer,
        BigDecimal montantEnRetard,
        BigDecimal tauxRecouvrement,
        long nombreCreancesEnRetard
) {
}
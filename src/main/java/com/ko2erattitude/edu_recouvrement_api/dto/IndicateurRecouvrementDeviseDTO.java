package com.ko2erattitude.edu_recouvrement_api.dto;

import java.math.BigDecimal;

public record IndicateurRecouvrementDeviseDTO(

        String devise,

        long nombreCreancesActives,
        long nombreCreancesAnnulees,
        long nombreCreancesSoldees,
        long nombreCreancesEnRetard,

        BigDecimal montantPrevu,
        BigDecimal montantPaye,
        BigDecimal resteAPayer,
        BigDecimal montantEnRetard,

        BigDecimal tauxRecouvrement

) {
}
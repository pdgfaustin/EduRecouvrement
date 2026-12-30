package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.PeriodiciteFrais;

import java.math.BigDecimal;
import java.util.UUID;

public record TarificationFraisResponseDTO(

        UUID idTarificationFrais,
        UUID idEtablissement,

        UUID idFrais,
        String codeFrais,
        String libelleFrais,

        UUID idAnneeAcademique,
        String libelleAnnee,

        UUID idNiveau,
        String codeNiveau,
        String libelleNiveau,

        BigDecimal montantPrevu,
        String devise,
        PeriodiciteFrais periodicite,
        boolean actif
) {
}
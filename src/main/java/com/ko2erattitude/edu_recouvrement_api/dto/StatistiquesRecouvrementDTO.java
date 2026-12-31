package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.AxeAnalyseRecouvrement;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record StatistiquesRecouvrementDTO(

        UUID idAnneeAcademique,
        String libelleAnnee,

        AxeAnalyseRecouvrement axe,

        LocalDate dateReference,

        List<StatistiquesRecouvrementGroupeDTO> groupes

) {
}
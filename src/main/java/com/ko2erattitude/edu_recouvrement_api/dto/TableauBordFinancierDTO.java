package com.ko2erattitude.edu_recouvrement_api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record TableauBordFinancierDTO(

        UUID idEtablissement,
        String nomEtablissement,

        UUID idAnneeAcademique,
        String libelleAnnee,

        LocalDate dateReference,

        long nombreInscriptions,
        long nombreInscriptionsActives,
        long nombreInscriptionsTerminees,
        long nombreInscriptionsAnnulees,

        long nombreCreancesActives,
        long nombreCreancesAnnulees,
        long nombreCreancesSoldees,
        long nombreCreancesEnRetard,

        List<IndicateurRecouvrementDeviseDTO> indicateursParDevise

) {
}
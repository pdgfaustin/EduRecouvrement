package com.ko2erattitude.edu_recouvrement_api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record SituationFinanciereApprenantDTO(

        UUID idApprenant,
        String matricule,
        String nom,
        String postnom,
        String prenom,

        LocalDate dateReference,

        long nombreInscriptions,
        long nombreCreancesActives,
        long nombreCreancesAnnulees,

        List<SoldeDeviseDTO> soldesGlobaux,

        List<SituationFinanciereInscriptionDTO> situationsParInscription

) {
}
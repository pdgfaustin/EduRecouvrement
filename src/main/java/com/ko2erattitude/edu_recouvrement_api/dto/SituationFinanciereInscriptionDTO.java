package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record SituationFinanciereInscriptionDTO(

        UUID idInscription,
        UUID idApprenant,
        String matricule,
        String nom,
        String postnom,
        String prenom,

        UUID idAnneeAcademique,
        String libelleAnnee,

        UUID idPromotion,
        String libellePromotion,

        StatutInscription statutInscription,
        EtatFinancierInscription etatFinancier,

        long nombreCreancesActives,
        long nombreCreancesAnnulees,

        LocalDate dateReference,

        List<SoldeDeviseDTO> soldes

) {
}
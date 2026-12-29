package com.ko2erattitude.edu_recouvrement_api.dto;
import java.time.LocalDate;
import java.util.UUID;

import com.ko2erattitude.edu_recouvrement_api.enums.StatutAnnee;

public record AnneeAcademiqueResponseDTO(

        UUID idAnneeAcademique,
        UUID idEtablissement,
        String libelleAnnee,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutAnnee statutAnnee

) {}
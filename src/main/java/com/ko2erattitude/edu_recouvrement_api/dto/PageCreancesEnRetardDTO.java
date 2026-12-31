package com.ko2erattitude.edu_recouvrement_api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PageCreancesEnRetardDTO(

        UUID idAnneeAcademique,
        String libelleAnnee,

        LocalDate dateReference,

        int page,
        int taille,

        long totalElements,
        long totalPages,

        List<CreanceEnRetardDTO> contenu

) {
}
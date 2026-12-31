package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.GranulariteEncaissement;

import java.time.LocalDate;
import java.util.List;

public record BilanEncaissementsDTO(

        LocalDate dateDebut,
        LocalDate dateFin,

        GranulariteEncaissement granularite,

        List<LigneEncaissementDTO> totauxParDevise,

        List<LigneEncaissementDTO> totauxParMode,

        List<LigneEncaissementDTO> evolution

) {
}
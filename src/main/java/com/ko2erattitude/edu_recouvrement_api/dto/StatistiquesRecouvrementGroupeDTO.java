package com.ko2erattitude.edu_recouvrement_api.dto;

import java.util.List;
import java.util.UUID;

public record StatistiquesRecouvrementGroupeDTO(

        UUID idGroupe,
        String codeGroupe,
        String libelleGroupe,

        List<IndicateurRecouvrementDeviseDTO> indicateursParDevise

) {
}
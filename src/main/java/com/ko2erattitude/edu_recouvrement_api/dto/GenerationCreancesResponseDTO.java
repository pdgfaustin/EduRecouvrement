package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.PeriodiciteFrais;

import java.util.List;
import java.util.UUID;

public record GenerationCreancesResponseDTO(

        UUID idInscription,
        PeriodiciteFrais periodicite,
        String periode,

        int nombreTarifications,
        int nombreCreancesCreees,
        int nombreCreancesExistantes,

        List<CreanceResponseDTO> creancesCreees
) {
}
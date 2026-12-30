package com.ko2erattitude.edu_recouvrement_api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record GenererCreancesDTO(

        @NotNull
        UUID idInscription,

        @Size(max = 30)
        String periode,

        @NotNull
        LocalDate dateEcheance
) {
}
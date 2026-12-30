package com.ko2erattitude.edu_recouvrement_api.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateInscriptionDTO(

        @NotNull
        UUID idApprenant,

        @NotNull
        UUID idAnneeAcademique,

        @NotNull
        UUID idPromotion
) {
}
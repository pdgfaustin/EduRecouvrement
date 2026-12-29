package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.LienParente;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateResponsableApprenantDTO(

        @NotNull
        UUID idUtilisateur,

        @NotNull
        UUID idApprenant,

        @NotNull
        LienParente lienParente

) {}
package com.ko2erattitude.edu_recouvrement_api.dto;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record CreatePromotionDTO(

        @NotNull
        UUID idNiveau,

        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9][A-Za-z0-9_-]{0,49}$")
        String codePromotion,

        @NotBlank
        @Size(max = 150)
        String libellePromotion
) {
}
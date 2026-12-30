package com.ko2erattitude.edu_recouvrement_api.dto;

import jakarta.validation.constraints.*;

public record CreateFraisDTO(

        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9][A-Za-z0-9_-]{0,49}$")
        String codeFrais,

        @NotBlank
        @Size(max = 150)
        String libelleFrais,

        @Size(max = 500)
        String description
) {
}
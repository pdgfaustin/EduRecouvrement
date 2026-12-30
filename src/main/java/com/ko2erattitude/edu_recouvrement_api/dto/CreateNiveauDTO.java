package com.ko2erattitude.edu_recouvrement_api.dto;

import jakarta.validation.constraints.*;

public record CreateNiveauDTO(

        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9][A-Za-z0-9_-]{0,29}$")
        String codeNiveau,

        @NotBlank
        @Size(max = 120)
        String libelleNiveau,

        @NotNull
        @Positive
        Integer ordreNiveau
) {
}

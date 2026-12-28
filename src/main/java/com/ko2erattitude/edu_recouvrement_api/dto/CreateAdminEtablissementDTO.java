package com.ko2erattitude.edu_recouvrement_api.dto;

import jakarta.validation.constraints.*;

public record CreateAdminEtablissementDTO(

        @NotBlank
        @Size(max = 150)
        String nomComplet,

        @NotBlank
        @Email
        @Size(max = 254)
        String email,

        @NotBlank
        @Size(min = 14, max = 72)
        String password

) {}
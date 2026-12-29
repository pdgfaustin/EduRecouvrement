package com.ko2erattitude.edu_recouvrement_api.dto;

import jakarta.validation.constraints.*;

public record CreateApprenantDTO(

        @NotBlank
        @Size(max = 50)
        String matricule,

        @NotBlank
        @Size(max = 100)
        String nom,

        @Size(max = 100)
        String postnom,

        @Size(max = 100)
        String prenom,

        @Size(max = 30)
        String telephoneContact

) {}
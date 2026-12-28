package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.RoleUtilisateur;
import jakarta.validation.constraints.*;
import java.util.UUID;

public record CreateUtilisateurEtablissementDTO(

        @NotBlank
        @Size(max = 150)
        String nomComplet,

        @NotBlank
        @Email
        @Size(max = 254)
        String email,

        @NotBlank
        @Size(min = 14, max = 72)
        String password,

        @NotNull
        RoleUtilisateur role,

        UUID idApprenant

) {}
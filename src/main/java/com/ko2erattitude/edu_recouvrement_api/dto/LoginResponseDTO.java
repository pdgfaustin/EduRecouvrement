package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.RoleUtilisateur;
import java.util.UUID;

public record LoginResponseDTO(

        String accessToken,
        String tokenType,
        long expiresIn,
        UUID idUtilisateur,
        RoleUtilisateur role,
        UUID idEtablissement,
        UUID idApprenant,
        String nomComplet

) {}
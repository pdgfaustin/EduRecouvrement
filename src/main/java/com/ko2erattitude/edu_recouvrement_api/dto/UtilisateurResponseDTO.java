package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.RoleUtilisateur;
import java.util.UUID;

public record UtilisateurResponseDTO(

        UUID idUtilisateur,
        String nomComplet,
        String email,
        RoleUtilisateur role,
        UUID idEtablissement,
        UUID idApprenant,
        boolean actif

) {}
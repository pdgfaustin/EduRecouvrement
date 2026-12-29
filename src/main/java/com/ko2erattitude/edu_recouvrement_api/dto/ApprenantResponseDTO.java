package com.ko2erattitude.edu_recouvrement_api.dto;

import java.util.UUID;

public record ApprenantResponseDTO(

        UUID idApprenant,
        UUID idEtablissement,
        String matricule,
        String nom,
        String postnom,
        String prenom,
        String telephoneContact,
        boolean actif

) {}
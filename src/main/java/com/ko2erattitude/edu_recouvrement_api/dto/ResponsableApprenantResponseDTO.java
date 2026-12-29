package com.ko2erattitude.edu_recouvrement_api.dto;

import java.time.Instant;
import java.util.UUID;

import com.ko2erattitude.edu_recouvrement_api.enums.LienParente;

public record ResponsableApprenantResponseDTO(

        UUID idResponsableApprenant,
        UUID idEtablissement,
        UUID idUtilisateur,
        UUID idApprenant,
        LienParente lienParente,
        boolean actif,
        Instant dateCreation

) {}
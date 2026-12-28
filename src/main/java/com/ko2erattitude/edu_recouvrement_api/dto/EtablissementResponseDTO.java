package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.Devise;
import java.time.Instant;
import java.util.UUID;

/**
 * @author Faustin PADINGANYI
 */
public record EtablissementResponseDTO(
    UUID idEtablissement,
    String codeEtablissement,
    String nomEtablissement,
    String adresse,
    String telephone,
    String email,
    Devise devise,
    boolean actif,
    Instant dateCreation
) {}
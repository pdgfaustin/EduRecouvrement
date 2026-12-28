package com.ko2erattitude.edu_recouvrement_api.dto;

import com.ko2erattitude.edu_recouvrement_api.enums.Devise;
import jakarta.validation.constraints.*;

/**
 * @author Faustin PADINGANYI
 */
public record EtablissementRequestDTO(

    @NotBlank
    @Size(max = 30)
    String codeEtablissement,

    @NotBlank
    @Size(max = 150)
    String nomEtablissement,

    @Size(max = 255)
    String adresse,

    @Pattern(
        regexp = "^[+][1-9][0-9]{7,14}$",
        message = "Le téléphone doit être au format international."
    )
    @Size(max = 30)
    String telephone,

    @Email
    @Size(max = 254)
    String email,

    @NotNull
    Devise devise

) {}
package com.ko2erattitude.edu_recouvrement_api.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CreateAnneeAcademiqueDTO(

        @NotBlank
        @Size(max = 30)
        String libelleAnnee,

        @NotNull
        LocalDate dateDebut,

        @NotNull
        LocalDate dateFin

) {}
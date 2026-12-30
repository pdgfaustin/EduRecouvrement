package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.CreanceService;

import jakarta.validation.Valid;
import com.ko2erattitude.edu_recouvrement_api.enums.PeriodiciteFrais;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/mon-etablissement/creances")
public class CreanceController {

    private final CreanceService creanceService;

    public CreanceController(CreanceService creanceService) {
        this.creanceService = creanceService;
    }

    @PostMapping("/generer/{periodicite}")
    public GenerationCreancesResponseDTO generer(
            @PathVariable PeriodiciteFrais periodicite,
            @Valid @RequestBody GenererCreancesDTO dto
    ) {
        return creanceService.generer(periodicite, dto);
    }

    @GetMapping("/inscriptions/{idInscription}")
    public List<CreanceResponseDTO> listerParInscription(
            @PathVariable UUID idInscription
    ) {
        return creanceService.listerParInscription(idInscription);
    }

    @GetMapping("/annees-academiques/{idAnneeAcademique}")
    public List<CreanceResponseDTO> listerParAnnee(
            @PathVariable UUID idAnneeAcademique
    ) {
        return creanceService.listerParAnnee(idAnneeAcademique);
    }
}
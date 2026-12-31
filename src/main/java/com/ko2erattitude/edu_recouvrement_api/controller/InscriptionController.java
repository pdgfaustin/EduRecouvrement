package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.InscriptionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/mon-etablissement/inscriptions")
public class InscriptionController {

    private final InscriptionService inscriptionService;

    public InscriptionController(
            InscriptionService inscriptionService
    ) {
        this.inscriptionService = inscriptionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InscriptionResponseDTO creer(
            @Valid @RequestBody CreateInscriptionDTO dto
    ) {
        return inscriptionService.creer(dto);
    }

    @GetMapping
    public List<InscriptionResponseDTO> lister(
            @RequestParam UUID idAnneeAcademique,
            @RequestParam(required = false) UUID idPromotion
    ) {

        return inscriptionService.lister(
                idAnneeAcademique,
                idPromotion
        );
    }

    @GetMapping("/apprenants/{idApprenant}")
    public List<InscriptionResponseDTO> historique(
            @PathVariable UUID idApprenant
    ) {
        return inscriptionService.historique(idApprenant);
    }

    @PatchMapping("/{idInscription}/statut")
    public InscriptionResponseDTO modifierStatut(
            @PathVariable UUID idInscription,
            @Valid @RequestBody ModifierStatutInscriptionDTO dto
    ) {

        return inscriptionService.modifierStatut(
                idInscription,
                dto
        );
    }
    @GetMapping("/{idInscription}/regularisations")
    public List<HistoriqueRegularisationResponseDTO>
        listerRegularisations(
            @PathVariable UUID idInscription
    ) {

        return inscriptionService.listerRegularisations(
                idInscription
        );
    }
}
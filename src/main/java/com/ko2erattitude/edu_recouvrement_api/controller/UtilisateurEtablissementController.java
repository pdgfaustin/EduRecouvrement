package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.UtilisateurEtablissementService;
import java.util.UUID;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mon-etablissement/utilisateurs")
public class UtilisateurEtablissementController {

    private final UtilisateurEtablissementService service;

    public UtilisateurEtablissementController(
            UtilisateurEtablissementService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponseDTO creer(
            @Valid @RequestBody CreateUtilisateurEtablissementDTO dto) {

        return service.creer(dto);
    }
    @GetMapping
    public PageUtilisateursDTO lister(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return service.lister(page, size);
    }
    @PatchMapping("/{idUtilisateur}/statut")
    public UtilisateurResponseDTO modifierStatut(
            @PathVariable UUID idUtilisateur,
            @Valid @RequestBody ModifierStatutUtilisateurDTO dto) {

        return service.modifierStatut(idUtilisateur, dto);
    }
}
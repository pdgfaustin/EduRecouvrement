package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.AdministrationUtilisateurService;

import jakarta.validation.Valid;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/etablissements/{idEtablissement}/administrateurs")
public class AdministrationUtilisateurController {

    private final AdministrationUtilisateurService service;

    public AdministrationUtilisateurController(
            AdministrationUtilisateurService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponseDTO creer(
            @PathVariable UUID idEtablissement,
            @Valid @RequestBody CreateAdminEtablissementDTO dto) {

        return service.creerAdminEtablissement(
                idEtablissement,
                dto
        );
    }
}
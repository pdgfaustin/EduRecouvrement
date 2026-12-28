package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.UtilisateurEtablissementService;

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
}
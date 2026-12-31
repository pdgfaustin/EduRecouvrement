package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.CompteEncaissementService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/mon-etablissement/comptes-encaissement")
public class CompteEncaissementController {

    private final CompteEncaissementService compteService;

    public CompteEncaissementController(
            CompteEncaissementService compteService
    ) {
        this.compteService = compteService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompteEncaissementResponseDTO creer(
            @Valid @RequestBody CreateCompteEncaissementDTO dto
    ) {
        return compteService.creer(dto);
    }

    @GetMapping
    public List<CompteEncaissementResponseDTO> lister() {
        return compteService.lister();
    }

    @PatchMapping("/{idCompteEncaissement}/etat")
    public CompteEncaissementResponseDTO modifierEtat(
            @PathVariable UUID idCompteEncaissement,
            @Valid @RequestBody ModifierEtatCompteEncaissementDTO dto
    ) {

        return compteService.modifierEtat(
                idCompteEncaissement,
                dto
        );
    }
}
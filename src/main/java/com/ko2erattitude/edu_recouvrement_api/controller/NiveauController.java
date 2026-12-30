package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.NiveauService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/mon-etablissement/niveaux")
public class NiveauController {

    private final NiveauService niveauService;

    public NiveauController(NiveauService niveauService) {
        this.niveauService = niveauService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NiveauResponseDTO creer(
            @Valid @RequestBody CreateNiveauDTO dto
    ) {
        return niveauService.creer(dto);
    }

    @GetMapping
    public List<NiveauResponseDTO> lister() {
        return niveauService.lister();
    }

    @PatchMapping("/{idNiveau}/etat")
    public NiveauResponseDTO modifierEtat(
            @PathVariable UUID idNiveau,
            @Valid @RequestBody ModifierEtatNiveauDTO dto
    ) {
        return niveauService.modifierEtat(idNiveau, dto);
    }
}
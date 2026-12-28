package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.EtablissementService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/etablissements")
public class EtablissementController {

    private final EtablissementService service;

    public EtablissementController(
            EtablissementService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EtablissementResponseDTO> creer(
            @Valid @RequestBody EtablissementRequestDTO dto) {

        EtablissementResponseDTO response = service.creer(dto);

        return ResponseEntity.created(
            URI.create("/api/etablissements/"
                + response.idEtablissement())
        ).body(response);
    }

    @GetMapping
    public List<EtablissementResponseDTO> lister(
            @RequestParam(
                name = "actifsSeulement",
                defaultValue = "false"
            ) boolean actifsSeulement) {

        return service.lister(actifsSeulement);
    }

    @GetMapping("/{id}")
    public EtablissementResponseDTO rechercher(
            @PathVariable("id") UUID id) {

        return service.rechercher(id);
    }

    @PutMapping("/{id}")
    public EtablissementResponseDTO modifier(
            @PathVariable("id") UUID id,
            @Valid @RequestBody EtablissementUpdateDTO dto) {

        return service.modifier(id, dto);
    }

    @PatchMapping("/{id}/activer")
    public EtablissementResponseDTO activer(
            @PathVariable("id") UUID id) {

        return service.changerStatut(id, true);
    }

    @PatchMapping("/{id}/desactiver")
    public EtablissementResponseDTO desactiver(
            @PathVariable("id") UUID id) {

        return service.changerStatut(id, false);
    }
}
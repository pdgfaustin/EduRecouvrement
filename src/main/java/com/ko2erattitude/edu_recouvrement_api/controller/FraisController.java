package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.FraisService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/mon-etablissement/frais")
public class FraisController {

    private final FraisService fraisService;

    public FraisController(FraisService fraisService) {
        this.fraisService = fraisService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FraisResponseDTO creer(
            @Valid @RequestBody CreateFraisDTO dto
    ) {
        return fraisService.creer(dto);
    }

    @GetMapping
    public List<FraisResponseDTO> lister() {
        return fraisService.lister();
    }

    @PatchMapping("/{idFrais}/etat")
    public FraisResponseDTO modifierEtat(
            @PathVariable UUID idFrais,
            @Valid @RequestBody ModifierEtatFraisDTO dto
    ) {
        return fraisService.modifierEtat(idFrais, dto);
    }
}
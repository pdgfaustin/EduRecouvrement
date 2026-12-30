package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.TarificationFraisService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/mon-etablissement/tarifications-frais")
public class TarificationFraisController {

    private final TarificationFraisService tarificationService;

    public TarificationFraisController(
            TarificationFraisService tarificationService
    ) {
        this.tarificationService = tarificationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TarificationFraisResponseDTO creer(
            @Valid @RequestBody CreateTarificationFraisDTO dto
    ) {
        return tarificationService.creer(dto);
    }

    @GetMapping
    public List<TarificationFraisResponseDTO> lister(
            @RequestParam UUID idAnneeAcademique,
            @RequestParam(required = false) UUID idNiveau
    ) {
        return tarificationService.lister(
                idAnneeAcademique,
                idNiveau
        );
    }

    @PatchMapping("/{idTarificationFrais}/etat")
    public TarificationFraisResponseDTO modifierEtat(
            @PathVariable UUID idTarificationFrais,
            @Valid @RequestBody ModifierEtatTarificationDTO dto
    ) {

        return tarificationService.modifierEtat(
                idTarificationFrais,
                dto
        );
    }
}
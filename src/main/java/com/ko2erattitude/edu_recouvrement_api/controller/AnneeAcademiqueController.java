package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.AnneeAcademiqueService;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mon-etablissement/annees-academiques")
public class AnneeAcademiqueController {

    private final AnneeAcademiqueService service;

    public AnneeAcademiqueController(
            AnneeAcademiqueService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnneeAcademiqueResponseDTO creer(
            @Valid @RequestBody CreateAnneeAcademiqueDTO dto) {

        return service.creer(dto);
    }

    @GetMapping
    public List<AnneeAcademiqueResponseDTO> lister() {

        return service.lister();
    }

    @PatchMapping("/{idAnneeAcademique}/statut")
    public AnneeAcademiqueResponseDTO modifierStatut(
            @PathVariable UUID idAnneeAcademique,
            @Valid @RequestBody ModifierStatutAnneeDTO dto) {

        return service.modifierStatut(
                idAnneeAcademique,
                dto
        );
    }
}
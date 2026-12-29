package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.ResponsableApprenantService;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mon-etablissement/responsables-apprenants")
public class ResponsableApprenantController {

    private final ResponsableApprenantService service;

    public ResponsableApprenantController(
            ResponsableApprenantService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponsableApprenantResponseDTO creer(
            @Valid @RequestBody CreateResponsableApprenantDTO dto) {

        return service.creer(dto);
    }

    @GetMapping
    public List<ResponsableApprenantResponseDTO> lister(
            @RequestParam UUID idUtilisateur) {

        return service.lister(idUtilisateur);
    }

    @PatchMapping("/{idResponsableApprenant}/statut")
    public ResponsableApprenantResponseDTO modifierStatut(
            @PathVariable UUID idResponsableApprenant,
            @Valid @RequestBody ModifierStatutResponsableDTO dto) {

        return service.modifierStatut(
                idResponsableApprenant,
                dto
        );
    }
}
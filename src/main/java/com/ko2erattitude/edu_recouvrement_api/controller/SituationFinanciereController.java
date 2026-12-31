package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.SituationFinanciereApprenantDTO;
import com.ko2erattitude.edu_recouvrement_api.dto.SituationFinanciereInscriptionDTO;
import com.ko2erattitude.edu_recouvrement_api.service.SituationFinanciereService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/mon-etablissement/situations-financieres")
@PreAuthorize("hasAnyRole('ADMIN_ETABLISSEMENT', 'AGENT_FINANCIER')")
public class SituationFinanciereController {

    private final SituationFinanciereService service;

    public SituationFinanciereController(
            SituationFinanciereService service) {

        this.service = service;
    }

    @GetMapping("/inscriptions/{idInscription}")
    public SituationFinanciereInscriptionDTO consulterInscription(
            @PathVariable UUID idInscription) {

        return service.consulterInscription(idInscription);
    }
    @GetMapping("/apprenants/{idApprenant}")
    public SituationFinanciereApprenantDTO consulterApprenant(
            @PathVariable UUID idApprenant) {

        return service.consulterApprenant(idApprenant);
    }
}
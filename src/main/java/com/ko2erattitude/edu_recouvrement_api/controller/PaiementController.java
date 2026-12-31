package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.PaiementService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/mon-etablissement/paiements")
public class PaiementController {

    private final PaiementService paiementService;

    public PaiementController(
            PaiementService paiementService
    ) {
        this.paiementService = paiementService;
    }

    @PostMapping("/comptant")
    public ResponseEntity<EnregistrementPaiementResponseDTO>
        enregistrerComptant(
            @Valid @RequestBody CreatePaiementComptantDTO dto
    ) {

        EnregistrementPaiementResponseDTO response =
                paiementService.enregistrerComptant(dto);

        return ResponseEntity
                .status(response.dejaEnregistre()
                        ? HttpStatus.OK
                        : HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/creances/{idCreance}")
    public List<PaiementResponseDTO> listerParCreance(
            @PathVariable UUID idCreance
    ) {
        return paiementService.listerParCreance(idCreance);
    }
    @PostMapping("/rapprochement")
    public ResponseEntity<RapprochementTransactionResponseDTO>
        rapprocher(
            @Valid @RequestBody RapprocherTransactionDTO dto
    ) {

        RapprochementTransactionResponseDTO response =
                paiementService.rapprocher(dto);

        return ResponseEntity
                .status(response.dejaEnregistre()
                        ? HttpStatus.OK
                        : HttpStatus.CREATED)
                .body(response);
    }
    @GetMapping("/transactions/{idTransaction}")
    public List<PaiementResponseDTO> listerParTransaction(
            @PathVariable UUID idTransaction
    ) {

        return paiementService.listerParTransaction(
                idTransaction
        );
    }
    @PatchMapping("/{idPaiement}/annuler")
    public PaiementResponseDTO annuler(
            @PathVariable UUID idPaiement,
            @Valid @RequestBody AnnulerPaiementDTO dto
    ) {
        return paiementService.annuler(
                idPaiement,
                dto
        );
    }
}
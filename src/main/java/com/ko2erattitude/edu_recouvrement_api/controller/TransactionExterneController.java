package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.TransactionExterneService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/mon-etablissement/transactions-externes")
public class TransactionExterneController {

    private final TransactionExterneService transactionService;

    public TransactionExterneController(
            TransactionExterneService transactionService
    ) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<EnregistrementTransactionResponseDTO>
        enregistrer(
            @Valid @RequestBody CreateTransactionExterneDTO dto
    ) {

        EnregistrementTransactionResponseDTO response =
                transactionService.enregistrer(dto);

        return ResponseEntity
                .status(response.dejaEnregistree()
                        ? HttpStatus.OK
                        : HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public List<TransactionExterneResponseDTO> lister() {
        return transactionService.lister();
    }

    @GetMapping("/{idTransaction}")
    public TransactionExterneResponseDTO rechercher(
            @PathVariable UUID idTransaction
    ) {
        return transactionService.rechercher(idTransaction);
    }

    @PatchMapping("/{idTransaction}/confirmer")
    public TransactionExterneResponseDTO confirmer(
            @PathVariable UUID idTransaction,
            @Valid @RequestBody ConfirmerTransactionDTO dto
    ) {
        return transactionService.confirmer(
                idTransaction,
                dto
        );
    }
}
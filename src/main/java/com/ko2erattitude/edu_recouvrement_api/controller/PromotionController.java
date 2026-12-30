package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.PromotionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/mon-etablissement/promotions")
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(
            PromotionService promotionService
    ) {
        this.promotionService = promotionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PromotionResponseDTO creer(
            @Valid @RequestBody CreatePromotionDTO dto
    ) {
        return promotionService.creer(dto);
    }

    @GetMapping
    public List<PromotionResponseDTO> lister(
            @RequestParam(required = false) UUID idNiveau
    ) {
        return promotionService.lister(idNiveau);
    }

    @PatchMapping("/{idPromotion}/etat")
    public PromotionResponseDTO modifierEtat(
            @PathVariable UUID idPromotion,
            @Valid @RequestBody ModifierEtatPromotionDTO dto
    ) {
        return promotionService.modifierEtat(
                idPromotion,
                dto
        );
    }
}
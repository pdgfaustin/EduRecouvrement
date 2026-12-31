package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.TableauBordFinancierDTO;
import com.ko2erattitude.edu_recouvrement_api.service.TableauBordFinancierService;

import com.ko2erattitude.edu_recouvrement_api.dto.StatistiquesRecouvrementDTO;
import com.ko2erattitude.edu_recouvrement_api.enums.AxeAnalyseRecouvrement;
import com.ko2erattitude.edu_recouvrement_api.exception.RequeteInvalideException;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

import com.ko2erattitude.edu_recouvrement_api.enums.GranulariteEncaissement;
import com.ko2erattitude.edu_recouvrement_api.dto.BilanEncaissementsDTO;

import com.ko2erattitude.edu_recouvrement_api.dto.PageCreancesEnRetardDTO;

import java.util.Locale;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/mon-etablissement/tableau-de-bord")
@PreAuthorize("hasAnyRole('ADMIN_ETABLISSEMENT', 'AGENT_FINANCIER')")
public class TableauBordFinancierController {

    private final TableauBordFinancierService service;

    public TableauBordFinancierController(
            TableauBordFinancierService service) {

        this.service = service;
    }

    @GetMapping("/annees-academiques/{idAnneeAcademique}")
    public TableauBordFinancierDTO consulter(
            @PathVariable UUID idAnneeAcademique) {

        return service.consulter(idAnneeAcademique);
    }
    @GetMapping("/annees-academiques/{idAnneeAcademique}/analyses/{axe}")
    public StatistiquesRecouvrementDTO consulterParAxe(
            @PathVariable UUID idAnneeAcademique,
            @PathVariable String axe) {

        AxeAnalyseRecouvrement axeAnalyse;

        try {

            axeAnalyse = AxeAnalyseRecouvrement.valueOf(
                    axe.toUpperCase(Locale.ROOT));

        } catch (IllegalArgumentException e) {

            throw new RequeteInvalideException(
                    "Axe d'analyse invalide. "
                    + "Valeurs autorisées : NIVEAU, PROMOTION, FRAIS.");
        }

        return service.consulterParAxe(
                idAnneeAcademique,
                axeAnalyse);
    }
    @GetMapping("/annees-academiques/{idAnneeAcademique}/creances-en-retard")
    public PageCreancesEnRetardDTO consulterCreancesEnRetard(

            @PathVariable UUID idAnneeAcademique,

            @RequestParam(required = false) UUID idPromotion,
            @RequestParam(required = false) UUID idNiveau,
            @RequestParam(required = false) UUID idFrais,
            @RequestParam(required = false) String devise,
            @RequestParam(required = false) String recherche,

            @RequestParam(defaultValue = "1") int joursRetardMinimum,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {

        return service.consulterCreancesEnRetard(
                idAnneeAcademique,
                idPromotion,
                idNiveau,
                idFrais,
                devise,
                recherche,
                joursRetardMinimum,
                page,
                taille
        );
    }
    @GetMapping("/encaissements")
    public BilanEncaissementsDTO consulterEncaissements(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateDebut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateFin,

            @RequestParam(defaultValue = "JOUR")
            String granularite) {

        GranulariteEncaissement granulariteEncaissement;

        try {

            granulariteEncaissement =
                    GranulariteEncaissement.valueOf(
                            granularite.toUpperCase(Locale.ROOT));

        } catch (IllegalArgumentException e) {

            throw new RequeteInvalideException(
                    "Granularité invalide. Valeurs autorisées : JOUR, MOIS.");
        }

        return service.consulterEncaissements(
                dateDebut,
                dateFin,
                granulariteEncaissement
        );
    }
}
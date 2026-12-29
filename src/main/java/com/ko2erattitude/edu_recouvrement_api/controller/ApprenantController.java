package com.ko2erattitude.edu_recouvrement_api.controller;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.service.ApprenantService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mon-etablissement/apprenants")
public class ApprenantController {

    private final ApprenantService service;

    public ApprenantController(ApprenantService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApprenantResponseDTO creer(
            @Valid @RequestBody CreateApprenantDTO dto) {

        return service.creer(dto);
    }
}
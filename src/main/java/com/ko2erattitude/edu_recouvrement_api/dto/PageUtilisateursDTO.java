package com.ko2erattitude.edu_recouvrement_api.dto;

import java.util.List;

public record PageUtilisateursDTO(

        List<UtilisateurResponseDTO> content,
        int page,
        int size,
        long totalElements,
        int totalPages

) {}
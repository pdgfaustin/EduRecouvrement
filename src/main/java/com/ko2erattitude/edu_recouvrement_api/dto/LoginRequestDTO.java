package com.ko2erattitude.edu_recouvrement_api.dto;

import jakarta.validation.constraints.*;

public record LoginRequestDTO(

        @NotBlank
        @Email
        @Size(max = 254)
        String email,

        @NotBlank
        @Size(max = 72)
        String password

) {}
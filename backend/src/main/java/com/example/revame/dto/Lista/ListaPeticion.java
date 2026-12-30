package com.example.revame.dto.Lista;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ListaPeticion(

    @NotBlank
    @Size(min = 3, max = 80)
    String nombre,

    @Size(max = 500)
    String descripcion

) {}

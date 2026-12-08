package com.example.revame.dto.Videojuego;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VideojuegoPeticion(

    @NotBlank
    @Size(min = 2, max = 150)
    String titulo,

    @Size(max = 2000)
    String descripcion,

    @NotBlank
    @Size(max = 80)
    String genero,

    @NotNull
    LocalDate fechaLanzamiento,

    @Size(max = 500)
    String portada

) {}

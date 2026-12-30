package com.example.revame.dto.Videojuego;

import java.time.LocalDate;

public record VideojuegoRespuesta(

    Long id,
    String titulo,
    String descripcion,
    String genero,
    LocalDate fechaLanzamiento,
    String portada

) {}

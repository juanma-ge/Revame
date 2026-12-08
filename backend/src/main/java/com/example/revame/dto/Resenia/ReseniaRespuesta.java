package com.example.revame.dto.Resenia;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReseniaRespuesta(

    Long id,
    BigDecimal puntuacion,
    String texto,
    LocalDateTime fechaCreacion,

    Long usuarioId,
    String nombreUsuario,

    Long videojuegoId,
    String tituloVideojuego

) {}

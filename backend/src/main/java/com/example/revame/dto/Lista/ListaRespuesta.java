package com.example.revame.dto.Lista;

import java.time.LocalDateTime;
import java.util.List;

public record ListaRespuesta(

    Long id,
    String nombre,
    String descripcion,
    LocalDateTime fechaCreacion,

    Long usuarioId,
    String nombreUsuario,

    List<VideojuegoLista> videojuegos

) {

    public record VideojuegoLista(
        Long id,
        String titulo
    ) {}
}

package com.example.revame.dto;

import java.util.List;

public record PaginaRespuesta<T>(

    List<T> contenido,
    int pagina,
    int tamanio,
    long totalElementos,
    int totalPaginas,
    boolean ultima

) {}

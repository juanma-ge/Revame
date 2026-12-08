package com.example.revame.controller;

import java.util.List;

import com.example.revame.service.VideojuegoServicio;
import com.example.revame.dto.Videojuego.VideojuegoPeticion;
import com.example.revame.dto.Videojuego.VideojuegoRespuesta;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/videojuegos")
public class VideojuegoControlador {

    private final VideojuegoServicio videojuegoServicio;

    public VideojuegoControlador(
            VideojuegoServicio videojuegoServicio) {

        this.videojuegoServicio = videojuegoServicio;
    }

    @PostMapping
    public ResponseEntity<VideojuegoRespuesta> crearVideojuego(
            @Valid @RequestBody VideojuegoPeticion peticion) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(videojuegoServicio.crearVideojuego(peticion));
    }

    @GetMapping
    public ResponseEntity<List<VideojuegoRespuesta>> listarVideojuegos() {

        return ResponseEntity.ok(
            videojuegoServicio.listarVideojuegos()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<VideojuegoRespuesta> consultarVideojuego(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            videojuegoServicio.consultarVideojuego(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<VideojuegoRespuesta> actualizarVideojuego(
            @PathVariable Long id,
            @Valid @RequestBody VideojuegoPeticion peticion) {

        return ResponseEntity.ok(
            videojuegoServicio.actualizarVideojuego(id, peticion)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarVideojuego(
            @PathVariable Long id) {

        videojuegoServicio.eliminarVideojuego(id);

        return ResponseEntity.noContent().build();
    }
}

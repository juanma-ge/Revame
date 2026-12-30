package com.example.revame.controller;

import java.util.List;

import com.example.revame.service.ListaServicio;
import com.example.revame.dto.Lista.ListaPeticion;
import com.example.revame.dto.Lista.ListaRespuesta;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listas")
public class ListaControlador {

    private final ListaServicio listaServicio;

    public ListaControlador(ListaServicio listaServicio) {
        this.listaServicio = listaServicio;
    }

    @PostMapping
    public ResponseEntity<ListaRespuesta> crearLista(
            @Valid @RequestBody ListaPeticion peticion,
            Authentication auth) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(listaServicio.crearLista(
                    peticion, auth.getName()
                ));
    }

    @GetMapping
    public ResponseEntity<List<ListaRespuesta>> listarListas() {

        return ResponseEntity.ok(
            listaServicio.listarListas()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ListaRespuesta> consultarLista(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            listaServicio.consultarLista(id)
        );
    }

    @GetMapping("/usuario/{id}")
    public ResponseEntity<List<ListaRespuesta>> listarPorUsuario(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            listaServicio.listarPorUsuario(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ListaRespuesta> actualizarLista(
            @PathVariable Long id,
            @Valid @RequestBody ListaPeticion peticion,
            Authentication auth) {

        return ResponseEntity.ok(
            listaServicio.actualizarLista(
                id, peticion, auth.getName()
            )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarLista(
            @PathVariable Long id,
            Authentication auth) {

        listaServicio.eliminarLista(id, auth.getName());

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{listaId}/videojuegos/{videojuegoId}")
    public ResponseEntity<ListaRespuesta> anadirVideojuego(
            @PathVariable Long listaId,
            @PathVariable Long videojuegoId,
            Authentication auth) {

        return ResponseEntity.ok(
            listaServicio.anadirVideojuego(
                listaId, videojuegoId, auth.getName()
            )
        );
    }

    @DeleteMapping("/{listaId}/videojuegos/{videojuegoId}")
    public ResponseEntity<ListaRespuesta> retirarVideojuego(
            @PathVariable Long listaId,
            @PathVariable Long videojuegoId,
            Authentication auth) {

        return ResponseEntity.ok(
            listaServicio.retirarVideojuego(
                listaId, videojuegoId, auth.getName()
            )
        );
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ListaRespuesta>> buscarPorNombre(
            @RequestParam String nombre) {

        return ResponseEntity.ok(
            listaServicio.buscarPorNombre(nombre)
        );
    }
}
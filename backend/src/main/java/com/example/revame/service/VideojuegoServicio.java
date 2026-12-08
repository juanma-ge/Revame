package com.example.revame.service;

import java.util.List;

import com.example.revame.entity.Videojuego;
import com.example.revame.entity.Lista;

import com.example.revame.repository.VideojuegoRepository;
import com.example.revame.repository.ListaRepository;

import com.example.revame.dto.Videojuego.VideojuegoPeticion;
import com.example.revame.dto.Videojuego.VideojuegoRespuesta;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class VideojuegoServicio {

    private final VideojuegoRepository videojuegoRepository;
    private final ListaRepository listaRepository;

    public VideojuegoServicio(
            VideojuegoRepository videojuegoRepository,
            ListaRepository listaRepository) {

        this.videojuegoRepository = videojuegoRepository;
        this.listaRepository = listaRepository;
    }

    @Transactional
    public VideojuegoRespuesta crearVideojuego(
            VideojuegoPeticion peticion) {

        Videojuego videojuego = new Videojuego();

        asignarDatos(videojuego, peticion);

        return convertirRespuesta(
            videojuegoRepository.save(videojuego)
        );
    }

    public List<VideojuegoRespuesta> listarVideojuegos() {

        return videojuegoRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    public VideojuegoRespuesta consultarVideojuego(Long id) {

        return convertirRespuesta(buscarPorId(id));
    }

    @Transactional
    public VideojuegoRespuesta actualizarVideojuego(
            Long id, VideojuegoPeticion peticion) {

        Videojuego videojuego = buscarPorId(id);

        asignarDatos(videojuego, peticion);

        return convertirRespuesta(
            videojuegoRepository.save(videojuego)
        );
    }

    @Transactional
    public void eliminarVideojuego(Long id) {

        Videojuego videojuego = buscarPorId(id);

        List<Lista> listas = listaRepository.findByVideojuegosId(id);

        for (Lista lista : listas) {

            lista.getVideojuegos().removeIf(
                juego -> juego.getId().equals(id)
            );
        }

        videojuegoRepository.delete(videojuego);
    }

    private Videojuego buscarPorId(Long id) {

        return videojuegoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Videojuego no encontrado"
                ));
    }

    private void asignarDatos(
            Videojuego videojuego,
            VideojuegoPeticion peticion) {

        videojuego.setTitulo(peticion.titulo());
        videojuego.setDescripcion(peticion.descripcion());
        videojuego.setGenero(peticion.genero());
        videojuego.setFechaLanzamiento(peticion.fechaLanzamiento());
        videojuego.setPortada(peticion.portada());
    }

    private VideojuegoRespuesta convertirRespuesta(
            Videojuego videojuego) {

        return new VideojuegoRespuesta(
            videojuego.getId(),
            videojuego.getTitulo(),
            videojuego.getDescripcion(),
            videojuego.getGenero(),
            videojuego.getFechaLanzamiento(),
            videojuego.getPortada()
        );
    }
}

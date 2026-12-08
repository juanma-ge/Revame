package com.example.revame.service;

import java.util.List;

import com.example.revame.entity.Videojuego;
import com.example.revame.exception.RecursoNoEncontradoException;
import com.example.revame.entity.Lista;

import com.example.revame.repository.VideojuegoRepository;
import com.example.revame.repository.ListaRepository;
import com.example.revame.dto.PaginaRespuesta;
import com.example.revame.dto.Videojuego.VideojuegoPeticion;
import com.example.revame.dto.Videojuego.VideojuegoRespuesta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.example.revame.dto.PaginaRespuesta;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class VideojuegoService {

    private final VideojuegoRepository videojuegoRepository;
    private final ListaRepository listaRepository;

    public VideojuegoService(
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
                videojuegoRepository.save(videojuego));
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
                videojuegoRepository.save(videojuego));
    }

    @Transactional
    public void eliminarVideojuego(Long id) {

        Videojuego videojuego = buscarPorId(id);

        List<Lista> listas = listaRepository.findByVideojuegosId(id);

        for (Lista lista : listas) {

            lista.getVideojuegos().removeIf(
                    juego -> juego.getId().equals(id));
        }

        videojuegoRepository.delete(videojuego);
    }

    private Videojuego buscarPorId(Long id) {

        return videojuegoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Videojuego no encontrado"));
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
                videojuego.getPortada());
    }

    public PaginaRespuesta<VideojuegoRespuesta> listarPaginados(
        int pagina, int tamanio, String ordenarPor,
        String direccion) {

    if (pagina < 0 || tamanio < 1 || tamanio > 100) {

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Parametros de paginacion incorrectos"
        );
    }

    if (!List.of("id", "titulo", "genero", "fechaLanzamiento")
            .contains(ordenarPor)) {

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Campo de ordenacion incorrecto"
        );
    }

    if (!direccion.equalsIgnoreCase("asc")
            && !direccion.equalsIgnoreCase("desc")) {

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Direccion de ordenacion incorrecta"
        );
    }

    Sort orden = direccion.equalsIgnoreCase("desc")
        ? Sort.by(ordenarPor).descending()
        : Sort.by(ordenarPor).ascending();

    PageRequest peticion = PageRequest.of(
        pagina, tamanio, orden
    );

    Page<VideojuegoRespuesta> resultado =
        videojuegoRepository.findAll(peticion)
            .map(this::convertirRespuesta);

    return new PaginaRespuesta<>(
        resultado.getContent(),
        resultado.getNumber(),
        resultado.getSize(),
        resultado.getTotalElements(),
        resultado.getTotalPages(),
        resultado.isLast()
    );
}
}

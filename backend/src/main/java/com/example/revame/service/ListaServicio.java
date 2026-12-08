package com.example.revame.service;

import java.util.List;

import com.example.revame.entity.Lista;
import com.example.revame.entity.Usuario;
import com.example.revame.entity.Videojuego;
import com.example.revame.enums.Rol;

import com.example.revame.repository.ListaRepository;
import com.example.revame.repository.UsuarioRepository;
import com.example.revame.repository.VideojuegoRepository;

import com.example.revame.dto.Lista.ListaPeticion;
import com.example.revame.dto.Lista.ListaRespuesta;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ListaServicio {

    private final ListaRepository listaRepository;
    private final UsuarioRepository usuarioRepository;
    private final VideojuegoRepository videojuegoRepository;

    public ListaServicio(
            ListaRepository listaRepository,
            UsuarioRepository usuarioRepository,
            VideojuegoRepository videojuegoRepository) {

        this.listaRepository = listaRepository;
        this.usuarioRepository = usuarioRepository;
        this.videojuegoRepository = videojuegoRepository;
    }

    @Transactional
    public ListaRespuesta crearLista(
            ListaPeticion peticion, String email) {

        Usuario usuario = buscarUsuario(email);

        Lista lista = new Lista();

        lista.setNombre(peticion.nombre());
        lista.setDescripcion(peticion.descripcion());
        lista.setUsuario(usuario);

        return convertirRespuesta(
            listaRepository.save(lista)
        );
    }

    public List<ListaRespuesta> listarListas() {

        return listaRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    public ListaRespuesta consultarLista(Long id) {

        return convertirRespuesta(buscarPorId(id));
    }

    public List<ListaRespuesta> listarPorUsuario(Long usuarioId) {

        return listaRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional
    public ListaRespuesta actualizarLista(
            Long id, ListaPeticion peticion, String email) {

        Lista lista = buscarPorId(id);

        comprobarPermisos(lista, email);

        lista.setNombre(peticion.nombre());
        lista.setDescripcion(peticion.descripcion());

        return convertirRespuesta(
            listaRepository.save(lista)
        );
    }

    @Transactional
    public void eliminarLista(Long id, String email) {

        Lista lista = buscarPorId(id);

        comprobarPermisos(lista, email);

        listaRepository.delete(lista);
    }

    @Transactional
    public ListaRespuesta anadirVideojuego(
            Long listaId, Long videojuegoId, String email) {

        Lista lista = buscarPorId(listaId);

        comprobarPermisos(lista, email);

        Videojuego videojuego = videojuegoRepository
                .findById(videojuegoId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Videojuego no encontrado"
                ));

        boolean existe = lista.getVideojuegos()
                .stream()
                .anyMatch(juego ->
                    juego.getId().equals(videojuegoId));

        if (existe) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El videojuego ya esta en la lista"
            );
        }

        lista.getVideojuegos().add(videojuego);

        return convertirRespuesta(
            listaRepository.save(lista)
        );
    }

    @Transactional
    public ListaRespuesta retirarVideojuego(
            Long listaId, Long videojuegoId, String email) {

        Lista lista = buscarPorId(listaId);

        comprobarPermisos(lista, email);

        boolean eliminado = lista.getVideojuegos()
                .removeIf(juego ->
                    juego.getId().equals(videojuegoId));

        if (!eliminado) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "El videojuego no esta en la lista"
            );
        }

        return convertirRespuesta(
            listaRepository.save(lista)
        );
    }

    public List<ListaRespuesta> buscarPorNombre(String nombre) {

        return listaRepository
                .findByNombreContainingIgnoreCase(nombre)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    private Lista buscarPorId(Long id) {

        return listaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lista no encontrada"
                ));
    }

    private Usuario buscarUsuario(String email) {

        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado"
                ));
    }

    private void comprobarPermisos(Lista lista, String email) {

        Usuario usuario = buscarUsuario(email);

        if (!lista.getUsuario().getId().equals(usuario.getId())
                && usuario.getRol() != Rol.ADMIN) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tienes permisos sobre esta lista"
            );
        }
    }

    private ListaRespuesta convertirRespuesta(Lista lista) {

        return new ListaRespuesta(
            lista.getId(),
            lista.getNombre(),
            lista.getDescripcion(),
            lista.getFechaCreacion(),
            lista.getUsuario().getId(),
            lista.getUsuario().getNombre(),

            lista.getVideojuegos()
                .stream()
                .map(juego -> new ListaRespuesta.VideojuegoLista(
                    juego.getId(),
                    juego.getTitulo()
                ))
                .toList()
        );
    }
}

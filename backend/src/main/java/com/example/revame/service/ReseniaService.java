package com.example.revame.service;

import java.util.List;

import com.example.revame.entity.Resenia;
import com.example.revame.entity.Usuario;
import com.example.revame.entity.Videojuego;
import com.example.revame.enums.Rol;

import com.example.revame.repository.ReseniaRepository;
import com.example.revame.repository.UsuarioRepository;
import com.example.revame.repository.VideojuegoRepository;

import com.example.revame.dto.Resenia.ReseniaPeticion;
import com.example.revame.dto.Resenia.ReseniaRespuesta;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ReseniaService {

    private final ReseniaRepository reseniaRepository;
    private final UsuarioRepository usuarioRepository;
    private final VideojuegoRepository videojuegoRepository;

    public ReseniaService(
            ReseniaRepository reseniaRepository,
            UsuarioRepository usuarioRepository,
            VideojuegoRepository videojuegoRepository) {

        this.reseniaRepository = reseniaRepository;
        this.usuarioRepository = usuarioRepository;
        this.videojuegoRepository = videojuegoRepository;
    }

    @Transactional
    public ReseniaRespuesta crearResenia(
            ReseniaPeticion peticion, String email) {

        Usuario usuario = buscarUsuario(email);

        Videojuego videojuego = videojuegoRepository
                .findById(peticion.videojuegoId())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Videojuego no encontrado"
                ));

        Resenia resenia = new Resenia();

        resenia.setUsuario(usuario);
        resenia.setVideojuego(videojuego);
        resenia.setPuntuacion(peticion.puntuacion());
        resenia.setTexto(peticion.texto());

        return convertirRespuesta(
            reseniaRepository.save(resenia)
        );
    }

    public List<ReseniaRespuesta> listarResenias() {

        return reseniaRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    public ReseniaRespuesta consultarResenia(Long id) {

        return convertirRespuesta(buscarPorId(id));
    }

    public List<ReseniaRespuesta> listarPorVideojuego(Long id) {

        return reseniaRepository.findByVideojuegoId(id)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    public List<ReseniaRespuesta> listarPorUsuario(Long id) {

        return reseniaRepository.findByUsuarioId(id)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional
    public ReseniaRespuesta actualizarResenia(
            Long id, ReseniaPeticion peticion, String email) {

        Resenia resenia = buscarPorId(id);

        comprobarPermisos(resenia, email);

        if (!resenia.getVideojuego().getId()
                .equals(peticion.videojuegoId())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No puedes cambiar el videojuego de la resenia"
            );
        }

        resenia.setPuntuacion(peticion.puntuacion());
        resenia.setTexto(peticion.texto());

        return convertirRespuesta(
            reseniaRepository.save(resenia)
        );
    }

    @Transactional
    public void eliminarResenia(Long id, String email) {

        Resenia resenia = buscarPorId(id);

        comprobarPermisos(resenia, email);

        reseniaRepository.delete(resenia);
    }

    private Resenia buscarPorId(Long id) {

        return reseniaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Resenia no encontrada"
                ));
    }

    private Usuario buscarUsuario(String email) {

        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado"
                ));
    }

    private void comprobarPermisos(
            Resenia resenia, String email) {

        Usuario usuario = buscarUsuario(email);

        if (!resenia.getUsuario().getId().equals(usuario.getId())
                && usuario.getRol() != Rol.ADMIN) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tienes permisos sobre esta resenia"
            );
        }
    }

    private ReseniaRespuesta convertirRespuesta(Resenia resenia) {

        return new ReseniaRespuesta(
            resenia.getId(),
            resenia.getPuntuacion(),
            resenia.getTexto(),
            resenia.getFechaCreacion(),
            resenia.getUsuario().getId(),
            resenia.getUsuario().getNombre(),
            resenia.getVideojuego().getId(),
            resenia.getVideojuego().getTitulo()
        );
    }
}

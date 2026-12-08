package com.example.revame.service;

import java.util.List;

import com.example.revame.entity.Usuario;
import com.example.revame.enums.Rol;
import com.example.revame.repository.UsuarioRepository;
import com.example.revame.dto.Usuario.UsuarioActualizacion;
import com.example.revame.dto.Usuario.UsuarioRespuesta;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class UsuarioServicio {

    private final UsuarioRepository usuarioRepository;

    public UsuarioServicio(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<UsuarioRespuesta> listarUsuarios(String email) {

        Usuario actual = buscarPorEmail(email);

        if (actual.getRol() != Rol.ADMIN) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tienes permisos"
            );
        }

        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    public UsuarioRespuesta consultarPerfil(String email) {

        return convertirRespuesta(buscarPorEmail(email));
    }

    public UsuarioRespuesta consultarUsuario(Long id, String email) {

        Usuario usuario = buscarPorId(id);

        comprobarPermisos(usuario, email);

        return convertirRespuesta(usuario);
    }

    @Transactional
    public UsuarioRespuesta actualizarUsuario(
            Long id,
            UsuarioActualizacion peticion,
            String email) {

        Usuario usuario = buscarPorId(id);

        comprobarPermisos(usuario, email);

        if (!usuario.getNombre().equals(peticion.nombre())
                && usuarioRepository.existsByNombre(peticion.nombre())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El nombre ya esta registrado"
            );
        }

        usuario.setNombre(peticion.nombre());
        usuario.setBiografia(peticion.biografia());

        return convertirRespuesta(
            usuarioRepository.save(usuario)
        );
    }

    @Transactional
    public void eliminarUsuario(Long id, String email) {

        Usuario usuario = buscarPorId(id);

        comprobarPermisos(usuario, email);

        usuarioRepository.delete(usuario);
    }

    private Usuario buscarPorId(Long id) {

        return usuarioRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private Usuario buscarPorEmail(String email) {

        return usuarioRepository.findByEmail(email) .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private void comprobarPermisos(Usuario usuario, String email) {

        Usuario actual = buscarPorEmail(email);

        if (!usuario.getId().equals(actual.getId()) && actual.getRol() != Rol.ADMIN) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tienes permisos"
            );
        }
    }

    private UsuarioRespuesta convertirRespuesta(Usuario usuario) {

        return new UsuarioRespuesta(
            usuario.getId(),
            usuario.getNombre(),
            usuario.getEmail(),
            usuario.getBiografia(),
            usuario.getRol(),
            usuario.getFechaRegistro()
        );
    }
}

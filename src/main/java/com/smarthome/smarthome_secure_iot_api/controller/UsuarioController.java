package com.smarthome.smarthome_secure_iot_api.controller;

import com.smarthome.smarthome_secure_iot_api.entity.Usuario;
import com.smarthome.smarthome_secure_iot_api.repository.UsuarioRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@CrossOrigin(origins = "http://localhost:5173")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    @PostMapping
public Usuario criarUsuario(@RequestBody Usuario usuario) {

    if (usuarioRepository.findByEmail(usuario.getEmail()).isPresent()) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "EMAIL_EXISTENTE"
        );
     }

     return usuarioRepository.save(usuario);
    }

    @PostMapping("/login")
    public Usuario login(@RequestBody Usuario usuario) {
    return usuarioRepository.findByEmail(usuario.getEmail())
            .filter(u -> u.getSenha().equals(usuario.getSenha()))
            .orElse(null); 
    }
}
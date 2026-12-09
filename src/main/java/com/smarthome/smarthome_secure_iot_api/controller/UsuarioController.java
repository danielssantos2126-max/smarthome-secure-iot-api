package com.smarthome.smarthome_secure_iot_api.controller;

import com.smarthome.smarthome_secure_iot_api.entity.Usuario;
import com.smarthome.smarthome_secure_iot_api.repository.UsuarioRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@CrossOrigin (origins = {"http://localhost:5173",
    "https://smarthome-secure-iot-ui.vercel.app"
})
   
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    private final BCryptPasswordEncoder passwordEncoder =
        new BCryptPasswordEncoder();

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario criarUsuario(@RequestBody Usuario usuario)
    {

        if (usuario.getNome() == null || usuario.getNome().isBlank()
             || usuario.getEmail() == null || usuario.getEmail().isBlank()
             || usuario.getSenha() == null || usuario.getSenha().isBlank()) {

         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "NOME_EMAIL_E_SENHA_OBRIGATORIOS"
         );
        }

      if (usuarioRepository.findByEmail(usuario.getEmail().trim()).isPresent()) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "EMAIL_EXISTENTE"
        );
        }

      usuario.setNome(usuario.getNome().trim());
      usuario.setEmail(usuario.getEmail().trim());
      usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));

     return usuarioRepository.save(usuario);
    }


    @PostMapping("/login")
    public Usuario login(@RequestBody Usuario usuario) {

    if (usuario.getEmail() == null || usuario.getSenha() == null) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "EMAIL_E_SENHA_OBRIGATORIOS"
        );
    }

    Usuario usuarioEncontrado = usuarioRepository
            .findByEmail(usuario.getEmail())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "EMAIL_OU_SENHA_INVALIDOS"
            ));

    if (!passwordEncoder.matches(
            usuario.getSenha(),
            usuarioEncontrado.getSenha())) {

        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "EMAIL_OU_SENHA_INVALIDOS"
        );
    }

    return usuarioEncontrado;
   }
} 
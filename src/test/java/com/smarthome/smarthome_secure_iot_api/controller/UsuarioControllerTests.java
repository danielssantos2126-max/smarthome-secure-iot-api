package com.smarthome.smarthome_secure_iot_api.controller;

import com.smarthome.smarthome_secure_iot_api.entity.Usuario;
import com.smarthome.smarthome_secure_iot_api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UsuarioController.class)
class UsuarioControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    void deveCadastrarUsuarioComSucessoESemExibirSenha() throws Exception {
        when(usuarioRepository.findByEmail("teste@exemplo.com"))
                .thenReturn(Optional.empty());

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocacao -> {
                    Usuario usuario = invocacao.getArgument(0);
                    usuario.setId(1L);
                    return usuario;
                });

        mockMvc.perform(post("/usuarios")
                        .contentType("application/json")
                        .content("""
                                {
                                    "nome": "Usuário Teste",
                                    "email": "teste@exemplo.com",
                                    "senha": "Senha123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Usuário Teste"))
                .andExpect(jsonPath("$.email").value("teste@exemplo.com"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void deveRetornar400QuandoCamposObrigatoriosEstaoVazios() throws Exception {
        mockMvc.perform(post("/usuarios")
                        .contentType("application/json")
                        .content("""
                                {
                                    "nome": "",
                                    "email": "teste@exemplo.com",
                                    "senha": "Senha123"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void deveRetornar409QuandoEmailJaExiste() throws Exception {
        Usuario existente = new Usuario();
        existente.setId(1L);
        existente.setNome("Usuário Existente");
        existente.setEmail("teste@exemplo.com");
        existente.setSenha(new BCryptPasswordEncoder().encode("Senha123"));

        when(usuarioRepository.findByEmail("teste@exemplo.com"))
                .thenReturn(Optional.of(existente));

        mockMvc.perform(post("/usuarios")
                        .contentType("application/json")
                        .content("""
                                {
                                    "nome": "Outro Usuário",
                                    "email": "teste@exemplo.com",
                                    "senha": "OutraSenha123"
                                }
                                """))
                .andExpect(status().isConflict());

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void deveRetornar401QuandoSenhaDoLoginEstaIncorreta() throws Exception {
        Usuario existente = new Usuario();
        existente.setId(1L);
        existente.setNome("Usuário Teste");
        existente.setEmail("teste@exemplo.com");
        existente.setSenha(new BCryptPasswordEncoder().encode("SenhaCorreta123"));

        when(usuarioRepository.findByEmail("teste@exemplo.com"))
                .thenReturn(Optional.of(existente));

        mockMvc.perform(post("/usuarios/login")
                        .contentType("application/json")
                        .content("""
                                {
                                    "email": "teste@exemplo.com",
                                    "senha": "SenhaErrada123"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRealizarLoginComSucessoESemExibirSenha() throws Exception {
        Usuario existente = new Usuario();
        existente.setId(1L);
        existente.setNome("Usuário Teste");
        existente.setEmail("teste@exemplo.com");
        existente.setSenha(new BCryptPasswordEncoder().encode("SenhaCorreta123"));

        when(usuarioRepository.findByEmail("teste@exemplo.com"))
                .thenReturn(Optional.of(existente));

        mockMvc.perform(post("/usuarios/login")
                        .contentType("application/json")
                        .content("""
                                {
                                    "email": "teste@exemplo.com",
                                    "senha": "SenhaCorreta123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Usuário Teste"))
                .andExpect(jsonPath("$.email").value("teste@exemplo.com"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }
}
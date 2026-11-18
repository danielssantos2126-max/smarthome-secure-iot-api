package com.smarthome.smarthome_secure_iot_api.controller;

import com.smarthome.smarthome_secure_iot_api.entity.Dispositivo;
import com.smarthome.smarthome_secure_iot_api.repository.DispositivoRepository;
import com.smarthome.smarthome_secure_iot_api.repository.HistoricoRepository;
import com.smarthome.smarthome_secure_iot_api.repository.NotificacaoRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DispositivoController.class)
class DispositivoControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DispositivoRepository dispositivoRepository;

    @MockitoBean
    private HistoricoRepository historicoRepository;

    @MockitoBean
    private NotificacaoRepository notificacaoRepository;

    @Test
    void deveListarDispositivos() throws Exception {
        Dispositivo dispositivo = new Dispositivo();
        dispositivo.setId(1L);
        dispositivo.setNome("Lâmpada da sala");
        dispositivo.setTipo("Lâmpada");
        dispositivo.setLigado(true);

        when(dispositivoRepository.findAll())
                .thenReturn(List.of(dispositivo));

        mockMvc.perform(get("/dispositivos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Lâmpada da sala"))
                .andExpect(jsonPath("$[0].tipo").value("Lâmpada"))
                .andExpect(jsonPath("$[0].ligado").value(true));
    }

    @Test
    void deveAlternarEstadoDoDispositivo() throws Exception {
        Dispositivo dispositivo = new Dispositivo();
        dispositivo.setId(1L);
        dispositivo.setNome("Lâmpada da sala");
        dispositivo.setTipo("Lâmpada");
        dispositivo.setLigado(true);

        when(dispositivoRepository.findById(1L))
                .thenReturn(Optional.of(dispositivo));

        when(dispositivoRepository.save(any(Dispositivo.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        mockMvc.perform(put("/dispositivos/1/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.ligado").value(false));

        verify(dispositivoRepository).save(dispositivo);
    }

    @Test
    void deveRetornar404QuandoDispositivoNaoExiste() throws Exception {
        when(dispositivoRepository.findById(99999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/dispositivos/99999/toggle"))
                .andExpect(status().isNotFound());
    }
}
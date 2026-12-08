package com.smarthome.smarthome_secure_iot_api.controller;

import com.smarthome.smarthome_secure_iot_api.entity.Alerta;
import com.smarthome.smarthome_secure_iot_api.repository.AlertaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = {
    "http://localhost:5173",
    "https://smarthome-secure-iot-ui.vercel.app"
})
@RestController
@RequestMapping("/alertas")
public class AlertaController {

    private final AlertaRepository alertaRepository;

    public AlertaController(AlertaRepository alertaRepository) {
        this.alertaRepository = alertaRepository;
    }

    @GetMapping
    public List<Alerta> listarAlertas() {
        return alertaRepository.findAll();
    }

    @PostMapping
    public Alerta criarAlerta(@RequestBody Alerta alerta) {
        return alertaRepository.save(alerta);
    }

    @PutMapping("/{id}/lido")
public Alerta alterarLeitura(
        @PathVariable Long id,
        @RequestBody Map<String, Boolean> dados) {

    if (dados == null || dados.get("lido") == null) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O campo lido é obrigatório"
        );
    }

    Alerta alerta = alertaRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Alerta não encontrado"
            ));

    alerta.setLido(dados.get("lido"));

    return alertaRepository.save(alerta);
}
}
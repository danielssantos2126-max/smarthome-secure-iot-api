package com.smarthome.smarthome_secure_iot_api.controller;

import com.smarthome.smarthome_secure_iot_api.entity.Dispositivo;
import com.smarthome.smarthome_secure_iot_api.repository.DispositivoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/dispositivos")
public class DispositivoController {

    private final DispositivoRepository dispositivoRepository;

    public DispositivoController(DispositivoRepository dispositivoRepository) {
        this.dispositivoRepository = dispositivoRepository;
    }

    @GetMapping
    public List<Dispositivo> listarDispositivos() {
        return dispositivoRepository.findAll();
    }

    @PostMapping
    public Dispositivo criarDispositivo(@RequestBody Dispositivo dispositivo) {
        return dispositivoRepository.save(dispositivo);
    }

    @PutMapping("/{id}/toggle")
    public Dispositivo alternarDispositivo(@PathVariable Long id) {
    Dispositivo dispositivo = dispositivoRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND,
        "Dispositivo não encontrado"
    ));
    dispositivo.setLigado(!dispositivo.isLigado());
    return dispositivoRepository.save(dispositivo);
    };
};
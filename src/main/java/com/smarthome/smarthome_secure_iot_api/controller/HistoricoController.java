package com.smarthome.smarthome_secure_iot_api.controller;

import com.smarthome.smarthome_secure_iot_api.entity.Historico;
import com.smarthome.smarthome_secure_iot_api.repository.HistoricoRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@CrossOrigin(origins = {
    "http://localhost:5173",
    "https://smarthome-secure-iot-ui.vercel.app"
})
@RequestMapping("/historico")
public class HistoricoController {

    private final HistoricoRepository historicoRepository;

    public HistoricoController(HistoricoRepository historicoRepository) {
        this.historicoRepository = historicoRepository;
    }

    @GetMapping
    public List<Historico> listarHistorico() {
        return historicoRepository.findAll();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirHistorico(@PathVariable Long id) {

        if (!historicoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        historicoRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
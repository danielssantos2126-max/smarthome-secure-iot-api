package com.smarthome.smarthome_secure_iot_api.controller;

import com.smarthome.smarthome_secure_iot_api.entity.Notificacao;
import com.smarthome.smarthome_secure_iot_api.repository.NotificacaoRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = {
    "http://localhost:5173",
    "https://smarthome-secure-iot-ui.vercel.app"
})
@RequestMapping("/notificacoes")
public class NotificacaoController {

    private final NotificacaoRepository notificacaoRepository;

    public NotificacaoController(NotificacaoRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    @GetMapping
    public List<Notificacao> listarNotificacoes() {
        return notificacaoRepository.findAll();
    }

    @PostMapping
    public Notificacao criarNotificacao(@RequestBody Notificacao notificacao) {
        return notificacaoRepository.save(notificacao);
    }

    @PutMapping("/{id}/lida")
public Notificacao alterarLeitura(
        @PathVariable Long id,
        @RequestBody Map<String, Boolean> dados) {

    if (dados == null || dados.get("lida") == null) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O campo lida é obrigatório"
        );
    }

    Notificacao notificacao = notificacaoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Notificação não encontrada"
            ));

    notificacao.setLida(dados.get("lida"));

    return notificacaoRepository.save(notificacao);
}
    @DeleteMapping("/{id}")
    public void excluirNotificacao(@PathVariable Long id) {

    if (!notificacaoRepository.existsById(id)) {
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Notificação não encontrada"
        );
    }

    notificacaoRepository.deleteById(id);
}
}
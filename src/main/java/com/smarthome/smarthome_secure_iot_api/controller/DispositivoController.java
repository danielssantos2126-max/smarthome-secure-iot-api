package com.smarthome.smarthome_secure_iot_api.controller;

import com.smarthome.smarthome_secure_iot_api.entity.Dispositivo;
import com.smarthome.smarthome_secure_iot_api.repository.DispositivoRepository;
import com.smarthome.smarthome_secure_iot_api.entity.Historico;
import com.smarthome.smarthome_secure_iot_api.repository.HistoricoRepository;
import com.smarthome.smarthome_secure_iot_api.entity.Notificacao;
import com.smarthome.smarthome_secure_iot_api.repository.NotificacaoRepository;
import com.smarthome.smarthome_secure_iot_api.entity.Alerta;
import com.smarthome.smarthome_secure_iot_api.repository.AlertaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@RestController

@CrossOrigin(origins = {
    "http://localhost:5173",
    "https://smarthome-secure-iot-ui.vercel.app"
})

@RequestMapping("/dispositivos")
public class DispositivoController {

    private final DispositivoRepository dispositivoRepository;
    private final HistoricoRepository historicoRepository;
    private final NotificacaoRepository notificacaoRepository;
    private final AlertaRepository alertaRepository;

    public DispositivoController(
        DispositivoRepository dispositivoRepository,
        HistoricoRepository historicoRepository,
        NotificacaoRepository notificacaoRepository,
        AlertaRepository alertaRepository) {

    this.dispositivoRepository = dispositivoRepository;
    this.historicoRepository = historicoRepository;
    this.notificacaoRepository = notificacaoRepository;
    this.alertaRepository = alertaRepository;
    }

    @GetMapping
    public List<Dispositivo> listarDispositivos() {
        return dispositivoRepository.findAll();
    }

    @PostMapping
    public Dispositivo criarDispositivo(@RequestBody Dispositivo dispositivo) {
        return dispositivoRepository.save(dispositivo);
    }

    @DeleteMapping("/{id}")
public void excluirDispositivo(@PathVariable Long id) {

    Dispositivo dispositivo = dispositivoRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Dispositivo não encontrado"
        ));

    dispositivoRepository.delete(dispositivo);
 }

 @PutMapping("/{id}")
public Dispositivo atualizarDispositivo(
        @PathVariable Long id,
        @RequestBody Dispositivo dados) {

    Dispositivo dispositivo = dispositivoRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Dispositivo não encontrado"
        ));

    dispositivo.setNome(dados.getNome());
    dispositivo.setTipo(dados.getTipo());

    return dispositivoRepository.save(dispositivo);
}

    @Transactional
    @PutMapping("/{id}/toggle")
    public Dispositivo alternarDispositivo(@PathVariable Long id) {

    Dispositivo dispositivo = dispositivoRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Dispositivo não encontrado"
        ));

    dispositivo.setLigado(!dispositivo.isLigado());

    Dispositivo dispositivoAtualizado = dispositivoRepository.save(dispositivo);

    String acao = dispositivoAtualizado.isLigado()
        ? "Ligado"
        : "Desligado";

    Historico atividade = new Historico(
        dispositivoAtualizado.getNome(),
        acao
    );

   historicoRepository.save(atividade);

 // Criar notificação automaticamente
 String titulo = dispositivoAtualizado.getNome() +
    (dispositivoAtualizado.isLigado() ? " ligada" : " desligada");

 String descricao = "O dispositivo " +
    dispositivoAtualizado.getNome() +
    (dispositivoAtualizado.isLigado()
        ? " foi ligado pelo sistema SmartHome Secure IoT."
        : " foi desligado pelo sistema SmartHome Secure IoT.");

 Notificacao notificacao = new Notificacao(
    titulo,
    descricao,
    dispositivoAtualizado.getNome()
);

notificacaoRepository.save(notificacao);

Alerta alerta = new Alerta(
    titulo,
    descricao,
    "Dispositivo"
);

alertaRepository.save(alerta);

return dispositivoAtualizado;
 }

 @Transactional
@PutMapping("/seguranca")
public List<Dispositivo> definirSeguranca(
        @RequestBody Map<String, Boolean> dados) {

    if (dados == null || dados.get("ativo") == null) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Informe se o sistema de segurança deve ser ativado."
        );
    }

    boolean ativo = dados.get("ativo");

    List<Dispositivo> atualizados = new ArrayList<>();

    for (Dispositivo dispositivo : dispositivoRepository.findAll()) {

        String tipo = dispositivo.getTipo();

        if ("Sensor".equalsIgnoreCase(tipo)
                || "Camera".equalsIgnoreCase(tipo)) {

            if (dispositivo.isLigado() != ativo) {

                dispositivo.setLigado(ativo);

                dispositivoRepository.save(dispositivo);

                String acao = ativo ? "Ativado" : "Desativado";

                historicoRepository.save(
                        new Historico(dispositivo.getNome(), acao)
                );

                String titulo = dispositivo.getNome()
                        + (ativo ? " ativado" : " desativado");

                String descricao = "O dispositivo "
                        + dispositivo.getNome()
                        + (ativo
                        ? " foi ativado pelo sistema SmartHome Secure IoT."
                        : " foi desativado pelo sistema SmartHome Secure IoT.");

                notificacaoRepository.save(
                        new Notificacao(
                                titulo,
                                descricao,
                                dispositivo.getNome()
                        )
                );

                alertaRepository.save(
        new Alerta(
                titulo,
                descricao,
                "Segurança"
         )
           );
            }

            atualizados.add(dispositivo);
        }
    }

    return atualizados;
 }
}
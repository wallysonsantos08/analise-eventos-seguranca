package com.wallyson.seguranca.controller;

import com.wallyson.seguranca.dto.EventoRequest;
import com.wallyson.seguranca.dto.EventoResponse;
import com.wallyson.seguranca.dto.ResumoResponse;
import com.wallyson.seguranca.model.EventoSeguranca;
import com.wallyson.seguranca.model.NivelRisco;
import com.wallyson.seguranca.repository.EventoRepository;
import com.wallyson.seguranca.service.ClassificadorRisco;
import com.wallyson.seguranca.service.ia.ServicoAnaliseIa;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Porta de entrada da API.
 *
 * O controller não pensa: ele recebe a requisição, chama o serviço e devolve
 * a resposta. Toda a regra de risco fica em ClassificadorRisco.
 */
@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    private final ClassificadorRisco classificador;
    private final ServicoAnaliseIa analiseIa;
    private final EventoRepository repository;

    public EventoController(ClassificadorRisco classificador,
                            ServicoAnaliseIa analiseIa,
                            EventoRepository repository) {
        this.classificador = classificador;
        this.analiseIa = analiseIa;
        this.repository = repository;
    }

    /** Recebe um evento e devolve a classificação de risco. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventoResponse analisar(@RequestBody @Valid EventoRequest request) {
        return salvarEAnalisar(request);
    }

    /** Recebe vários eventos de uma vez. */
    @PostMapping("/lote")
    @ResponseStatus(HttpStatus.CREATED)
    public List<EventoResponse> analisarLote(@RequestBody @Valid List<EventoRequest> requests) {
        return requests.stream()
                .map(this::salvarEAnalisar)
                .toList();
    }

    /** Lista os eventos, opcionalmente filtrando por nível de risco. */
    @GetMapping
    public List<EventoResponse> listar(@RequestParam(required = false) NivelRisco nivel) {
        List<EventoSeguranca> eventos = nivel == null
                ? repository.findAll()
                : repository.findByNivelRisco(nivel);

        return eventos.stream()
                .map(EventoResponse::de)
                .toList();
    }

    /** Conta quantos eventos existem em cada nível. */
    @GetMapping("/resumo")
    public ResumoResponse resumo() {
        Map<NivelRisco, Long> porNivel = new EnumMap<>(NivelRisco.class);
        for (NivelRisco nivel : NivelRisco.values()) {
            porNivel.put(nivel, repository.countByNivelRisco(nivel));
        }
        return new ResumoResponse(repository.count(), porNivel);
    }

    /** Busca um evento pelo id. */
    @GetMapping("/{id}")
    public ResponseEntity<EventoResponse> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(EventoResponse::de)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Fluxo de análise, usado pelos dois endpoints de entrada:
     * classifica pelas regras, pede a revisão da IA (se ligada) e salva.
     */
    private EventoResponse salvarEAnalisar(EventoRequest request) {
        EventoSeguranca evento = new EventoSeguranca(
                request.tipo(),
                request.origem(),
                request.usuario(),
                request.detalhes(),
                request.dataEvento()
        );

        classificador.classificar(evento);
        analiseIa.revisar(evento);

        return EventoResponse.de(repository.save(evento));
    }
}

package com.wallyson.seguranca.service;

import com.wallyson.seguranca.model.EventoSeguranca;
import com.wallyson.seguranca.service.regras.RegraRisco;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Soma as regras e define o nível de risco do evento.
 *
 * O Spring injeta aqui TODAS as classes que implementam RegraRisco.
 * Para acrescentar uma regra nova, você não mexe nesta classe:
 * cria a regra, anota com @Component, e ela passa a valer.
 */
@Service
public class ClassificadorRisco {

    /** Teto da pontuação: nada passa de 100. */
    private static final int PONTUACAO_MAXIMA = 100;

    private final List<RegraRisco> regras;

    public ClassificadorRisco(List<RegraRisco> regras) {
        this.regras = regras;
    }

    /**
     * Analisa o evento e grava o resultado nele mesmo.
     *
     * @return o evento já classificado
     */
    public EventoSeguranca classificar(EventoSeguranca evento) {
        RegraRisco.EventoParaAnalise dados = new RegraRisco.EventoParaAnalise(
                evento.getTipo(),
                evento.getOrigem(),
                evento.getUsuario(),
                evento.getDetalhes()
        );

        List<RegraRisco.ResultadoRegra> aplicadas = new ArrayList<>();

        // Avalia cada regra e guarda só as que somaram pontos.
        for (RegraRisco regra : regras) {
            RegraRisco.ResultadoRegra resultado = regra.avaliar(dados);
            if (resultado != null && resultado.aplicou()) {
                aplicadas.add(resultado);
            }
        }

        // Soma tudo, sem passar do teto.
        int pontuacao = aplicadas.stream()
                .mapToInt(RegraRisco.ResultadoRegra::pontos)
                .sum();
        pontuacao = Math.min(pontuacao, PONTUACAO_MAXIMA);

        // Junta os motivos em um texto só, ordenados do mais grave para o menos.
        String motivos = aplicadas.stream()
                .sorted(Comparator.comparingInt(RegraRisco.ResultadoRegra::pontos).reversed())
                .map(RegraRisco.ResultadoRegra::motivo)
                .collect(Collectors.joining("; "));

        if (motivos.isBlank()) {
            motivos = "nenhum sinal de risco identificado pelas regras";
        }

        evento.aplicarAnalise(pontuacao, motivos);
        return evento;
    }
}

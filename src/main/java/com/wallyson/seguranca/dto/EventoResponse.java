package com.wallyson.seguranca.dto;

import com.wallyson.seguranca.model.EventoSeguranca;
import com.wallyson.seguranca.model.NivelRisco;
import com.wallyson.seguranca.model.TipoEvento;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Dados que saem da API.
 *
 * Repare que os motivos são guardados no banco como um texto só ("a; b; c")
 * e devolvidos aqui como lista. Assim o front-end não precisa separar na mão.
 */
public record EventoResponse(
        Long id,
        TipoEvento tipo,
        String origem,
        String usuario,
        String detalhes,
        int pontuacao,
        NivelRisco nivelRisco,
        List<String> motivos,
        String revisaoIa,
        LocalDateTime dataEvento,
        LocalDateTime dataAnalise
) {

    /** Converte a entidade do banco no formato que a API devolve. */
    public static EventoResponse de(EventoSeguranca evento) {
        List<String> listaMotivos = evento.getMotivos() == null || evento.getMotivos().isBlank()
                ? List.of()
                : Arrays.asList(evento.getMotivos().split("; "));

        return new EventoResponse(
                evento.getId(),
                evento.getTipo(),
                evento.getOrigem(),
                evento.getUsuario(),
                evento.getDetalhes(),
                evento.getPontuacao(),
                evento.getNivelRisco(),
                listaMotivos,
                evento.getRevisaoIa(),
                evento.getDataEvento(),
                evento.getDataAnalise()
        );
    }
}

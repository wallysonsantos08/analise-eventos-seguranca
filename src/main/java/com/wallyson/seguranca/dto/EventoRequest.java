package com.wallyson.seguranca.dto;

import com.wallyson.seguranca.model.TipoEvento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * Dados que chegam para ser analisados.
 *
 * É um record porque só carrega informação: quem recebe não pode alterá-lo.
 * Separar o que entra da entidade do banco evita que alguém de fora defina,
 * por exemplo, a pontuação do próprio evento.
 */
public record EventoRequest(

        @NotNull(message = "o tipo do evento é obrigatório")
        TipoEvento tipo,

        @NotBlank(message = "a origem do evento é obrigatória")
        String origem,

        String usuario,

        String detalhes,

        LocalDateTime dataEvento
) {
}

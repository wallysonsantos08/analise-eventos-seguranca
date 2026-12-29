package com.wallyson.seguranca.service.ia;

import com.wallyson.seguranca.model.EventoSeguranca;
import org.springframework.stereotype.Service;

/**
 * Monta o prompt enviado ao Gemini.
 *
 * A ideia é simples: entregar ao modelo o evento e a classificação que as
 * regras já deram, e pedir uma revisão em uma frase, em português.
 *
 * Manter o prompt em uma classe só é proposital: quando você quiser ajustá-lo,
 * sabe exatamente onde mexer.
 */
@Service
public class ServicoAnaliseIa {

    private final ClienteGemini cliente;

    public ServicoAnaliseIa(ClienteGemini cliente) {
        this.cliente = cliente;
    }

    /** Completa a análise com a revisão da IA, se ela estiver ligada. */
    public void revisar(EventoSeguranca evento) {
        if (!cliente.configurado()) {
            return;
        }
        String revisao = cliente.revisarClassificacao(montarPrompt(evento));
        if (revisao != null) {
            evento.aplicarRevisaoIa(revisao);
        }
    }

    private String montarPrompt(EventoSeguranca evento) {
        return """
                Você é um analista de segurança da informação.

                Evento recebido:
                - Tipo: %s
                - Origem: %s
                - Usuário: %s
                - Detalhes: %s

                As regras locais classificaram este evento como %s, com %d de 100 pontos.
                Motivos considerados: %s

                Responda em português, em no máximo 3 frases:
                1) você concorda com esse nível de risco?
                2) o que deveria ser feito agora?
                """.formatted(
                evento.getTipo(),
                evento.getOrigem(),
                evento.getUsuario() == null ? "não informado" : evento.getUsuario(),
                evento.getDetalhes() == null ? "não informado" : evento.getDetalhes(),
                evento.getNivelRisco(),
                evento.getPontuacao(),
                evento.getMotivos()
        );
    }
}

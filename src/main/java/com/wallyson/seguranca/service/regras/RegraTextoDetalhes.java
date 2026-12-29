package com.wallyson.seguranca.service.regras;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Examina o texto de detalhes procurando sinais de gravidade.
 *
 * É aqui que textos como "15 tentativas em 2 minutos" ou "fora do horário"
 * aumentam a pontuação.
 */
@Component
public class RegraTextoDetalhes implements RegraRisco {

    /** Procura um número seguido de palavras como "tentativas". */
    private static final Pattern REPETICAO =
            Pattern.compile("(\\d+)\\s*(tentativas?|vezes|acessos?|erros?)", Pattern.CASE_INSENSITIVE);

    /** Quantidade a partir da qual a repetição passa a pesar. */
    private static final int LIMITE_REPETICAO = 5;

    @Override
    public ResultadoRegra avaliar(EventoParaAnalise evento) {
        if (evento.detalhes() == null || evento.detalhes().isBlank()) {
            return ResultadoRegra.nenhum();
        }

        String texto = evento.detalhes();

        // 1) Repetição: muitas tentativas em pouco tempo indicam ataque automatizado.
        Matcher matcher = REPETICAO.matcher(texto);
        if (matcher.find()) {
            int quantidade = Integer.parseInt(matcher.group(1));
            if (quantidade >= LIMITE_REPETICAO) {
                return ResultadoRegra.de(25,
                        quantidade + " tentativas em pouco tempo");
            }
        }

        // 2) Palavras-chave que indicam ação deliberada ou fora do comum.
        String minusculo = texto.toLowerCase();
        if (minusculo.contains("fora do horário") || minusculo.contains("madrugada")) {
            return ResultadoRegra.de(15, "atividade fora do horário comercial");
        }
        if (minusculo.contains("senha") && minusculo.contains("alterada")) {
            return ResultadoRegra.de(20, "alteração de senha");
        }
        if (minusculo.contains("desconhecido") || minusculo.contains("suspeito")) {
            return ResultadoRegra.de(15, "comportamento descrito como suspeito");
        }

        return ResultadoRegra.nenhum();
    }
}

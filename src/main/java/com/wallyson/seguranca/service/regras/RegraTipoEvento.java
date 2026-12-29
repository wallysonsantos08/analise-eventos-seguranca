package com.wallyson.seguranca.service.regras;

import com.wallyson.seguranca.model.TipoEvento;
import org.springframework.stereotype.Component;

/**
 * Dá pontos conforme a gravidade do tipo do evento.
 *
 * Esta é a regra de base: mesmo sem nenhuma outra informação, um tipo de evento
 * já diz muito sobre o risco.
 */
@Component
public class RegraTipoEvento implements RegraRisco {

    @Override
    public ResultadoRegra avaliar(EventoParaAnalise evento) {
        if (evento.tipo() == null) {
            return ResultadoRegra.nenhum();
        }

        return switch (evento.tipo()) {
            case TENTATIVA_LOGIN_FALHA -> ResultadoRegra.de(20, "tentativa de login falha");
            case ACESSO_ORIGEM_ESTRANHA -> ResultadoRegra.de(30, "acesso de origem fora do padrão");
            case TRANSFERENCIA_ARQUIVO -> ResultadoRegra.de(25, "transferência de arquivo");
            case SOFTWARE_NAO_AUTORIZADO -> ResultadoRegra.de(35, "software não autorizado");
            case ALTERACAO_PERMISSOES -> ResultadoRegra.de(40, "alteração de permissões");
            case VARREDURA_REDE -> ResultadoRegra.de(30, "varredura de rede");
            case OUTRO -> ResultadoRegra.de(10, "evento de tipo não classificado");
        };
    }
}

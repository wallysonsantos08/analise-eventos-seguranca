package com.wallyson.seguranca.service.regras;

import com.wallyson.seguranca.model.TipoEvento;
import org.springframework.stereotype.Component;

/**
 * Soma dois sinais fracos em um sinal forte.
 *
 * Um login falha sozinho é comum. Vindo de fora da rede e com usuário
 * administrativo, é outra história: é o padrão clássico de ataque de força bruta.
 * Esta regra existe para capturar essa combinação.
 */
@Component
public class RegraCombinacao implements RegraRisco {

    @Override
    public ResultadoRegra avaliar(EventoParaAnalise evento) {
        boolean loginFalho = evento.tipo() == TipoEvento.TENTATIVA_LOGIN_FALHA;
        boolean usuarioAdmin = evento.usuario() != null
                && evento.usuario().toLowerCase().contains("admin");
        boolean origemExterna = evento.origem() != null
                && !evento.origem().startsWith("10.")
                && !evento.origem().startsWith("192.168.")
                && !evento.origem().equals("localhost");

        if (loginFalho && usuarioAdmin && origemExterna) {
            return ResultadoRegra.de(30,
                    "combinação de login falho, usuário administrativo e origem externa");
        }
        return ResultadoRegra.nenhum();
    }
}

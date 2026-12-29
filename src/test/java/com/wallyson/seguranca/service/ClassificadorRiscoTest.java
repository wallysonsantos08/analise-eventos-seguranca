package com.wallyson.seguranca.service;

import com.wallyson.seguranca.model.EventoSeguranca;
import com.wallyson.seguranca.model.NivelRisco;
import com.wallyson.seguranca.model.TipoEvento;
import com.wallyson.seguranca.service.regras.RegraCombinacao;
import com.wallyson.seguranca.service.regras.RegraOrigemExterna;
import com.wallyson.seguranca.service.regras.RegraRisco;
import com.wallyson.seguranca.service.regras.RegraTextoDetalhes;
import com.wallyson.seguranca.service.regras.RegraTipoEvento;
import com.wallyson.seguranca.service.regras.RegraUsuarioPrivilegiado;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes da classificação de risco.
 *
 * São eles que garantem que mexer em uma regra não quebra as outras:
 * rode com "mvn test".
 */
class ClassificadorRiscoTest {

    private ClassificadorRisco classificador() {
        List<RegraRisco> regras = List.of(
                new RegraTipoEvento(),
                new RegraUsuarioPrivilegiado(),
                new RegraTextoDetalhes(),
                new RegraOrigemExterna(),
                new RegraCombinacao()
        );
        return new ClassificadorRisco(regras);
    }

    @Test
    void eventoComumDeveSerRiscoBaixo() {
        EventoSeguranca evento = new EventoSeguranca(
                TipoEvento.OUTRO, "192.168.0.10", "joao", "acesso normal", null);

        classificador().classificar(evento);

        assertEquals(NivelRisco.BAIXO, evento.getNivelRisco());
    }

    @Test
    void ataqueDeForcaBrutaDeveSerRiscoCritico() {
        EventoSeguranca evento = new EventoSeguranca(
                TipoEvento.TENTATIVA_LOGIN_FALHA,
                "203.0.113.45",
                "admin",
                "15 tentativas em 2 minutos",
                null);

        classificador().classificar(evento);

        // 20 (tipo) + 30 (usuário admin) + 25 (repetição) + 20 (origem externa) + 30 (combinação)
        assertEquals(100, evento.getPontuacao());
        assertEquals(NivelRisco.CRITICO, evento.getNivelRisco());
    }

    @Test
    void pontuacaoNaoDevePassarDeCem() {
        EventoSeguranca evento = new EventoSeguranca(
                TipoEvento.ALTERACAO_PERMISSOES,
                "203.0.113.45",
                "root",
                "20 tentativas suspeitas fora do horário",
                null);

        classificador().classificar(evento);

        assertEquals(100, evento.getPontuacao());
    }

    @Test
    void deveRegistrarOsMotivosDaClassificacao() {
        EventoSeguranca evento = new EventoSeguranca(
                TipoEvento.ACESSO_ORIGEM_ESTRANHA, "203.0.113.45", "maria", "acesso novo", null);

        classificador().classificar(evento);

        assertTrue(evento.getMotivos().contains("origem externa"));
    }
}

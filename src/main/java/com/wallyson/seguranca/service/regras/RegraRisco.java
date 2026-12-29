package com.wallyson.seguranca.service.regras;

import com.wallyson.seguranca.model.TipoEvento;

/**
 * Uma regra de risco.
 *
 * Cada regra olha para o evento e diz: "isso vale X pontos, e o motivo é este".
 * O classificador soma todas as regras que se aplicam.
 *
 * Para criar uma regra nova, implemente esta interface e anote a classe com
 * @Component: o Spring injeta todas automaticamente.
 */
public interface RegraRisco {

    /** Devolve a contribuição da regra para o risco. */
    ResultadoRegra avaliar(EventoParaAnalise evento);

    /**
     * Os dados que as regras podem consultar.
     *
     * É um record: uma classe imutável de dados, criada para carregar
     * informação entre camadas sem poder ser alterada no caminho.
     */
    record EventoParaAnalise(
            TipoEvento tipo,
            String origem,
            String usuario,
            String detalhes
    ) {
    }

    /**
     * Resultado da avaliação.
     *
     * @param pontos quanto a regra soma (0 quando ela não se aplica)
     * @param motivo texto explicando a regra, mostrado ao usuário
     */
    record ResultadoRegra(int pontos, String motivo) {

        public static ResultadoRegra nenhum() {
            return new ResultadoRegra(0, null);
        }

        public static ResultadoRegra de(int pontos, String motivo) {
            return new ResultadoRegra(pontos, motivo);
        }

        public boolean aplicou() {
            return pontos > 0;
        }
    }
}

package com.wallyson.seguranca.model;

/**
 * Nível de risco de um evento.
 *
 * Usar um enum em vez de String evita erro de digitação e deixa claro,
 * no código, quais valores existem.
 */
public enum NivelRisco {

    BAIXO,
    MEDIO,
    ALTO,
    CRITICO;

    /**
     * Converte uma pontuação (0 a 100) em nível de risco.
     *
     * A regra fica aqui, junto do enum, para não existir em dois lugares
     * com valores diferentes.
     */
    public static NivelRisco porPontuacao(int pontuacao) {
        if (pontuacao >= 75) {
            return CRITICO;
        }
        if (pontuacao >= 50) {
            return ALTO;
        }
        if (pontuacao >= 25) {
            return MEDIO;
        }
        return BAIXO;
    }
}

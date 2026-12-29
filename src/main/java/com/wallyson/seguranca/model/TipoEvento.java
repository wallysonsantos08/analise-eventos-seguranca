package com.wallyson.seguranca.model;

/**
 * Tipos de evento que a aplicação entende.
 *
 * Se chegar um tipo desconhecido, o evento ainda é aceito:
 * ele só não ganha os pontos extras daquele tipo.
 */
public enum TipoEvento {

    /** Alguém tentou entrar e errou a senha. */
    TENTATIVA_LOGIN_FALHA,

    /** Acesso vindo de um país ou rede fora do padrão. */
    ACESSO_ORIGEM_ESTRANHA,

    /** Arquivo grande saindo da rede. */
    TRANSFERENCIA_ARQUIVO,

    /** Programa desconhecido instalado ou executado. */
    SOFTWARE_NAO_AUTORIZADO,

    /** Alteração de permissões de usuário. */
    ALTERACAO_PERMISSOES,

    /** Varredura de portas ou de endpoints. */
    VARREDURA_REDE,

    /** Qualquer coisa que não se encaixa nas opções acima. */
    OUTRO
}

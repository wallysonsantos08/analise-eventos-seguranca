package com.wallyson.seguranca.dto;

import com.wallyson.seguranca.model.NivelRisco;

import java.util.Map;

/**
 * Resumo da base: quantos eventos existem em cada nível de risco.
 *
 * Usado no endpoint /api/eventos/resumo, que serve para uma visão rápida
 * do que está guardado.
 */
public record ResumoResponse(
        long total,
        Map<NivelRisco, Long> porNivel
) {
}

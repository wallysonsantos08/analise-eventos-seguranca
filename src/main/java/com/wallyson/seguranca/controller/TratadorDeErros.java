package com.wallyson.seguranca.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Converte erros em respostas legíveis.
 *
 * Sem isto, um campo faltando devolve um JSON enorme do Spring.
 * Com isto, o cliente da API recebe uma frase que dá para entender.
 */
@RestControllerAdvice
public class TratadorDeErros {

    /** Campo obrigatório ausente ou inválido. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> tratarValidacao(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(erro -> campos.put(erro.getField(), erro.getDefaultMessage()));

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("dataHora", LocalDateTime.now());
        resposta.put("status", 400);
        resposta.put("mensagem", "dados inválidos na requisição");
        resposta.put("campos", campos);
        return resposta;
    }

    /** Qualquer outro erro inesperado. */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, Object> tratarGenerico(Exception e) {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("dataHora", LocalDateTime.now());
        resposta.put("status", 500);
        resposta.put("mensagem", e.getMessage());
        return resposta;
    }
}

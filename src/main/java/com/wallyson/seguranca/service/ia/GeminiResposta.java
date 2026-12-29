package com.wallyson.seguranca.service.ia;

import java.util.List;

/**
 * Espelho da resposta da API do Gemini.
 *
 * A resposta vem assim:
 *
 * {
 *   "candidates": [
 *     { "content": { "parts": [ { "text": "..." } ] } }
 *   ]
 * }
 *
 * Estes records existem só para o Jackson (o conversor JSON do Spring)
 * transformar esse JSON em objetos Java.
 */
public record GeminiResposta(List<Candidate> candidates) {

    public record Candidate(Content content) {
    }

    public record Content(List<Part> parts) {
    }

    public record Part(String text) {
    }
}

package com.wallyson.seguranca.service.ia;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Cliente do Gemini.
 *
 * Ele usa o RestClient que o próprio Spring Boot fornece, então não há
 * biblioteca extra para instalar: a chamada HTTP é montada aqui mesmo.
 *
 * Se a chave não estiver configurada, o método devolve null e a aplicação
 * segue funcionando só com as regras locais.
 */
@Component
public class ClienteGemini {

    private final RestClient restClient;
    private final String apiKey;
    private final String modelo;
    private final String urlBase;

    public ClienteGemini(@Value("${gemini.api-key:}") String apiKey,
                         @Value("${gemini.modelo:gemini-1.5-flash}") String modelo,
                         @Value("${gemini.url:https://generativelanguage.googleapis.com/v1beta/models}") String urlBase) {
        this.restClient = RestClient.create();
        this.apiKey = apiKey;
        this.modelo = modelo;
        this.urlBase = urlBase;
    }

    /** Diz se a integração está ligada. */
    public boolean configurado() {
        return apiKey != null && !apiKey.isBlank();
    }

    /**
     * Pede ao Gemini uma revisão da classificação.
     *
     * @return o texto devolvido pela IA, ou null se a integração estiver desligada
     *         ou se a chamada falhar.
     */
    public String revisarClassificacao(String prompt) {
        if (!configurado()) {
            return null;
        }

        String url = urlBase + "/" + modelo + ":generateContent?key=" + apiKey;

        // Corpo no formato que a API do Gemini espera.
        Map<String, Object> corpo = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", prompt)))
                )
        );

        try {
            GeminiResposta resposta = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(corpo)
                    .retrieve()
                    .body(GeminiResposta.class);

            return extrairTexto(resposta);
        } catch (Exception e) {
            // Falha na IA não pode derrubar a análise: as regras locais já responderam.
            System.err.println("Gemini indisponível: " + e.getMessage());
            return null;
        }
    }

    /** Percorre a resposta do Gemini até chegar no texto. */
    private String extrairTexto(GeminiResposta resposta) {
        if (resposta == null || resposta.candidates() == null || resposta.candidates().isEmpty()) {
            return null;
        }
        GeminiResposta.Candidate candidato = resposta.candidates().get(0);
        if (candidato.content() == null || candidato.content().parts() == null) {
            return null;
        }
        return candidato.content().parts().stream()
                .map(GeminiResposta.Part::text)
                .filter(t -> t != null && !t.isBlank())
                .collect(Collectors.joining(" "));
    }
}

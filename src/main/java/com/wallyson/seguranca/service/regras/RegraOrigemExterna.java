package com.wallyson.seguranca.service.regras;

import org.springframework.stereotype.Component;

/**
 * Dá pontos quando a origem do evento está fora da rede interna.
 *
 * IPs da faixa 10.x, 192.168.x e 172.16.x a 172.31.x são redes privadas,
 * ou seja, vêm de dentro da organização. Os outros vêm de fora.
 */
@Component
public class RegraOrigemExterna implements RegraRisco {

    @Override
    public ResultadoRegra avaliar(EventoParaAnalise evento) {
        String origem = evento.origem();
        if (origem == null || origem.isBlank()) {
            return ResultadoRegra.nenhum();
        }

        // Pode chegar como "203.0.113.45:8080" ou como nome de host.
        String ip = origem.contains(":") ? origem.substring(0, origem.indexOf(':')) : origem;

        if (ehRedeInterna(ip)) {
            return ResultadoRegra.nenhum();
        }
        return ResultadoRegra.de(20, "origem externa à rede interna");
    }

    private boolean ehRedeInterna(String ip) {
        return ip.startsWith("10.")
                || ip.startsWith("192.168.")
                || ip.matches("172\\.(1[6-9]|2[0-9]|3[01])\\..*")
                || ip.equals("127.0.0.1")
                || ip.equals("localhost");
    }
}

package com.wallyson.seguranca.service.regras;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * Dá pontos quando o evento envolve um usuário privilegiado.
 *
 * O mesmo evento é mais grave se acontece com um administrador:
 * o estrago possível é maior.
 */
@Component
public class RegraUsuarioPrivilegiado implements RegraRisco {

    private static final List<String> USUARIOS_PRIVILEGIADOS =
            List.of("admin", "administrador", "root", "superuser", "sa");

    @Override
    public ResultadoRegra avaliar(EventoParaAnalise evento) {
        if (evento.usuario() == null || evento.usuario().isBlank()) {
            return ResultadoRegra.nenhum();
        }

        String usuario = evento.usuario().toLowerCase(Locale.ROOT);

        // equals() compara o nome inteiro; contains() pega variações como "admin.local".
        boolean privilegiado = USUARIOS_PRIVILEGIADOS.stream()
                .anyMatch(p -> usuario.equals(p) || usuario.contains(p));

        if (privilegiado) {
            return ResultadoRegra.de(30, "usuário com perfil administrativo");
        }
        return ResultadoRegra.nenhum();
    }
}

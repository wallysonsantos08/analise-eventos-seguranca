# analise-eventos-seguranca

API em **Java 17 + Spring Boot** que classifica automaticamente o **risco** de eventos de segurança.

O projeto nasceu de um projeto acadêmico (SENAC PIT) e foi organizado aqui para estudo: ele tenta
deixar claro, em português, *como* um backend recebe eventos, calcula um nível de risco e usa uma IA
para revisar essa decisão.

---

## 1. O que a aplicação faz

1. Recebe um **evento de segurança** (tipo, origem, usuário, horário, detalhes).
2. Calcula um **nível de risco** com regras locais: `BAIXO`, `MEDIO`, `ALTO` ou `CRITICO`.
3. Opcionalmente, consulta o **Gemini** para revisar a classificação e explicar o motivo.
4. Guarda tudo em banco e permite consultar o histórico.

O ponto importante: **as regras locais funcionam sozinhas**. A IA é uma camada a mais, não um
requisito para a aplicação rodar. Isso é de propósito — assim você não depende de internet nem de
chave de API para testar.

## 2. Como rodar

Pré-requisitos: **Java 17** e **Maven**.

```bash
git clone https://github.com/wallysonsantos08/analise-eventos-seguranca.git
cd analise-eventos-seguranca
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`. O console do H2 fica em `http://localhost:8080/h2-console`.

Sem nenhuma configuração, a aplicação funciona com as regras locais.

### Ligando o Gemini (opcional)

Pegue uma chave gratuita no Google AI Studio e exporte antes de rodar:

```bash
export GEMINI_API_KEY="sua-chave-aqui"
mvn spring-boot:run
```

Com a variável definida, cada evento classificado é reenviado ao Gemini, que devolve uma revisão
do risco e uma justificativa em texto. Sem ela, esse passo é simplesmente ignorado.

## 3. Endpoints

| Método | Caminho | Para que serve |
|---|---|---|
| `POST` | `/api/eventos` | Envia um evento e recebe a classificação de risco |
| `GET` | `/api/eventos` | Lista os eventos já analisados |
| `GET` | `/api/eventos/{id}` | Busca um evento específico |
| `GET` | `/api/eventos/resumo` | Conta quantos eventos existem por nível de risco |
| `POST` | `/api/eventos/lote` | Envia vários eventos de uma vez |

### Exemplo com `curl`

```bash
curl -X POST http://localhost:8080/api/eventos \
  -H "Content-Type: application/json" \
  -d '{
    "tipo": "TENTATIVA_LOGIN_FALHA",
    "origem": "203.0.113.45",
    "usuario": "admin",
    "detalhes": "15 tentativas em 2 minutos"
  }'
```

Resposta:

```json
{
  "id": 1,
  "tipo": "TENTATIVA_LOGIN_FALHA",
  "nivelRisco": "CRITICO",
  "pontuacao": 100,
  "motivos": [
    "usuário com perfil administrativo",
    "combinação de login falho, usuário administrativo e origem externa",
    "15 tentativas em pouco tempo",
    "origem externa à rede interna",
    "tentativa de login falha"
  ],
  "revisaoIa": null
}
```

## 4. Como o risco é calculado

Cada regra soma pontos; no fim, a pontuação define o nível:

| Pontuação | Nível |
|---|---|
| 0 a 24 | `BAIXO` |
| 25 a 49 | `MEDIO` |
| 50 a 74 | `ALTO` |
| 75 ou mais | `CRITICO` |

As regras ficam todas em `RegraRisco` e são fáceis de acrescentar: basta criar uma nova
implementação de `RegraRisco` e o Spring a registra sozinho.

| Regra | Quando soma | Pontos |
|---|---|---|
| `RegraTipoEvento` | sempre, pelo tipo do evento | 10 a 40 |
| `RegraUsuarioPrivilegiado` | usuário admin, root, sa | 30 |
| `RegraTextoDetalhes` | repetição, fora do horário, senha alterada | 15 a 25 |
| `RegraOrigemExterna` | origem fora da rede interna | 20 |
| `RegraCombinacao` | login falho + admin + origem externa | 30 |

A pontuação para em 100.

## 5. Estrutura do projeto

```
src/main/java/com/wallyson/seguranca/
├── AnaliseEventosApplication.java   # ponto de entrada
├── controller/                      # endpoints HTTP
├── service/                         # regras de negócio
│   ├── ClassificadorRisco.java      # soma as regras e define o nível
│   ├── regras/                      # cada regra de risco isolada
│   └── ia/                          # integração com o Gemini
├── repository/                      # acesso ao banco (Spring Data)
├── model/                           # entidades
└── dto/                             # dados que entram e saem da API
```

## 6. Testes

```bash
mvn test
```

Os testes em `ClassificadorRiscoTest` cobrem os casos principais: evento comum (risco baixo),
ataque de força bruta (risco crítico), teto de pontuação e registro dos motivos.

## 7. Próximos passos (ideias para você evoluir)

- Trocar o H2 por PostgreSQL.
- Guardar o histórico de classificações de um mesmo evento.
- Criar um endpoint que devolve os eventos agrupados por origem.
- Autenticação com Spring Security.

## 8. Tecnologias

Java 17 · Spring Boot 3 · Spring Data JPA · H2 · Maven · Gemini API

---

Projeto de estudo de Wallyson José de Santana Santos.

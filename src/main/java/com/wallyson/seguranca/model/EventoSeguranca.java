package com.wallyson.seguranca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Evento de segurança já analisado.
 *
 * Cada linha desta tabela guarda o que chegou (tipo, origem, usuário, detalhes)
 * e o resultado da análise (nível, pontuação, motivos e a revisão da IA).
 */
@Entity
@Table(name = "eventos")
public class EventoSeguranca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEvento tipo;

    /** IP ou host de onde o evento veio. */
    @Column(nullable = false)
    private String origem;

    /** Usuário envolvido, quando existir. */
    private String usuario;

    /** Texto livre com o que aconteceu. */
    @Column(length = 1000)
    private String detalhes;

    /** Quanto maior, mais grave. Vai de 0 a 100. */
    @Column(nullable = false)
    private int pontuacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NivelRisco nivelRisco;

    /** Motivos que levaram à pontuação, separados por ponto e vírgula. */
    @Column(length = 1000)
    private String motivos;

    /** Texto devolvido pela IA, quando ela estiver ligada. */
    @Column(length = 2000)
    private String revisaoIa;

    /** Quando o evento aconteceu. Se não vier, o serviço usa o horário atual. */
    private LocalDateTime dataEvento;

    /** Quando a análise foi feita. */
    @Column(nullable = false)
    private LocalDateTime dataAnalise;

    protected EventoSeguranca() {
        // O JPA exige um construtor sem argumentos.
    }

    public EventoSeguranca(TipoEvento tipo, String origem, String usuario, String detalhes,
                           LocalDateTime dataEvento) {
        this.tipo = tipo;
        this.origem = origem;
        this.usuario = usuario;
        this.detalhes = detalhes;
        this.dataEvento = dataEvento == null ? LocalDateTime.now() : dataEvento;
        this.dataAnalise = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public TipoEvento getTipo() {
        return tipo;
    }

    public String getOrigem() {
        return origem;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getDetalhes() {
        return detalhes;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public NivelRisco getNivelRisco() {
        return nivelRisco;
    }

    public String getMotivos() {
        return motivos;
    }

    public String getRevisaoIa() {
        return revisaoIa;
    }

    public LocalDateTime getDataEvento() {
        return dataEvento;
    }

    public LocalDateTime getDataAnalise() {
        return dataAnalise;
    }

    /** Chamado pelo serviço depois de somar as regras. */
    public void aplicarAnalise(int pontuacao, String motivos) {
        this.pontuacao = pontuacao;
        this.motivos = motivos;
        this.nivelRisco = NivelRisco.porPontuacao(pontuacao);
        this.dataAnalise = LocalDateTime.now();
    }

    /** Chamado quando a IA revisa a classificação. */
    public void aplicarRevisaoIa(String revisao) {
        this.revisaoIa = revisao;
    }
}

package br.unifor.resgateorbital.servidor.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "partidas")
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Dificuldade dificuldade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Local local;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private TipoMissao tipoMissao;

    @Column(nullable = false)
    private int pontuacao;

    @Column(nullable = false)
    private int passageirosResgatados;

    @Column(nullable = false)
    private int duracaoSegundos;

    @Column(nullable = false)
    private Instant registradaEm;

    protected Partida() {
    }

    public Partida(
            Usuario usuario,
            Dificuldade dificuldade,
            Local local,
            TipoMissao tipoMissao,
            int pontuacao,
            int passageirosResgatados,
            int duracaoSegundos,
            Instant registradaEm
    ) {
        this.usuario = usuario;
        this.dificuldade = dificuldade;
        this.local = local;
        this.tipoMissao = tipoMissao;
        this.pontuacao = pontuacao;
        this.passageirosResgatados = passageirosResgatados;
        this.duracaoSegundos = duracaoSegundos;
        this.registradaEm = registradaEm;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public Local getLocal() {
        return local;
    }

    public TipoMissao getTipoMissao() {
        return tipoMissao;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public int getPassageirosResgatados() {
        return passageirosResgatados;
    }

    public int getDuracaoSegundos() {
        return duracaoSegundos;
    }

    public Instant getRegistradaEm() {
        return registradaEm;
    }
}

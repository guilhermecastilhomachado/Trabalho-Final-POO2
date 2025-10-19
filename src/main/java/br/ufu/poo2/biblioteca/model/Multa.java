package br.ufu.poo2.biblioteca.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

import br.ufu.poo2.biblioteca.strategy.PagamentoStrategy;
import br.ufu.poo2.biblioteca.state.EstadoMulta;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Multa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double valor;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @Temporal(TemporalType.DATE)
    private Date dataEmprestimo;

    @Temporal(TemporalType.DATE)
    private Date dataDevolucao;

    @Temporal(TemporalType.DATE)
    private Date dataMulta;

    // Novos campos para o sistema aperfeiçoado
    @Column(name = "estado_multa")
    private String estadoMultaString = "PENDENTE"; // PENDENTE, VENCIDA, PAGA, ABSOLVIDA

    @Column(name = "valor_com_juros")
    private double valorComJuros;

    @Column(name = "absolvida_por_admin")
    private boolean absolvidaPorAdmin = false;

    @Column(name = "observacoes_admin")
    private String observacoesAdmin;

    @Transient // marking as transient as strategy instances are not to be persisted
    private PagamentoStrategy pagamentoStrategy;

    @Transient
    private EstadoMulta estado;

    public Multa(double valor) {
        this.valor = valor;
        this.dataMulta = new Date(); // assuming the fine is generated at the moment of creation
        this.valorComJuros = valor;
    }

    public boolean realizarPagamento() {
        if (estado != null && estado.podeSerPaga()) {
            boolean sucesso = pagamentoStrategy.realizarPagamento(valorComJuros);
            if (sucesso) {
                this.estadoMultaString = "PAGA";
                atualizarEstado();
            }
            return sucesso;
        }
        return false;
    }

    public void absolverMulta(String observacoes) {
        if (estado != null && estado.podeSerAbsolvida()) {
            this.estadoMultaString = "ABSOLVIDA";
            this.absolvidaPorAdmin = true;
            this.observacoesAdmin = observacoes;
            this.valorComJuros = 0.0;
            atualizarEstado();
        }
    }

    public void calcularValorComJuros() {
        if (estado != null) {
            this.valorComJuros = estado.calcularValorComJuros();
        }
    }

    public void atualizarEstado() {
        // Factory method para criar o estado apropriado
        switch (estadoMultaString) {
            case "PENDENTE":
                this.estado = new br.ufu.poo2.biblioteca.state.MultaPendente(this);
                break;
            case "VENCIDA":
                this.estado = new br.ufu.poo2.biblioteca.state.MultaVencida(this);
                break;
            case "PAGA":
                this.estado = new br.ufu.poo2.biblioteca.state.MultaPaga(this);
                break;
            case "ABSOLVIDA":
                this.estado = new br.ufu.poo2.biblioteca.state.MultaAbsolvida(this);
                break;
        }
    }

    public void setEstado(EstadoMulta novoEstado) {
        this.estado = novoEstado;
        this.estadoMultaString = novoEstado.getDescricaoEstado().toUpperCase();
    }
}

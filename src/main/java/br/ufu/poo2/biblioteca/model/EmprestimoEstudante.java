package br.ufu.poo2.biblioteca.model;

import java.util.Calendar;
import java.util.Date;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Transient;

@Entity
@DiscriminatorValue("Estudante")
public class EmprestimoEstudante extends Emprestimo {

    public EmprestimoEstudante() {
        super();
    }

    @Override
    public void defineDatas() {
        setDataEmprestimo(new Date());

        // Usa a configuração específica do livro ao invés de valor fixo
        if (getLivro() != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(getDataEmprestimo());
            cal.add(Calendar.DAY_OF_MONTH, getLivro().getPrazoEmprestimoDias());
            setDataDevolucao(cal.getTime());
        } else {
            // Fallback para 7 dias se não houver livro configurado
            Calendar cal = Calendar.getInstance();
            cal.setTime(getDataEmprestimo());
            cal.add(Calendar.DAY_OF_MONTH, 7);
            setDataDevolucao(cal.getTime());
        }
    }

    @Override
    public float calcularPagamento() {
        // Estudantes não pagam taxa base, apenas multas por atraso
        return 0.0f;
    }
}

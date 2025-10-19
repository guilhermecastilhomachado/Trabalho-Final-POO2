package br.ufu.poo2.biblioteca.model;

import java.util.Calendar;
import java.util.Date;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Professor")
public class EmprestimoProfessor extends Emprestimo {

    public EmprestimoProfessor() {
        super();
    }

    @Override
    public void defineDatas() {
        setDataEmprestimo(new Date());

        // Usa a configuração específica do livro, com multiplicador para professores
        if (getLivro() != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(getDataEmprestimo());
            // Professores têm prazo estendido: 3x o prazo normal do livro
            int prazoExtendido = getLivro().getPrazoEmprestimoDias() * 3;
            cal.add(Calendar.DAY_OF_MONTH, prazoExtendido);
            setDataDevolucao(cal.getTime());
        } else {
            // Fallback para 6 meses se não houver livro configurado
            Calendar cal = Calendar.getInstance();
            cal.setTime(getDataEmprestimo());
            cal.add(Calendar.MONTH, 6);
            setDataDevolucao(cal.getTime());
        }
    }

    @Override
    public float calcularPagamento() {
        // Professores não pagam taxa base, apenas multas por atraso
        return 0.0f;
    }
}

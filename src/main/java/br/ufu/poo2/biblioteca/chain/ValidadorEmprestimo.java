package br.ufu.poo2.biblioteca.chain;

import br.ufu.poo2.biblioteca.model.Emprestimo;
import br.ufu.poo2.biblioteca.model.Usuario;
import br.ufu.poo2.biblioteca.model.Livro;

/**
 * Padrão Chain of Responsibility para validações de empréstimo
 * Cada validador tem uma responsabilidade específica
 */
public abstract class ValidadorEmprestimo {
    protected ValidadorEmprestimo proximoValidador;

    public void setProximo(ValidadorEmprestimo proximo) {
        this.proximoValidador = proximo;
    }

    public void validar(Usuario usuario, Livro livro) throws Exception {
        if (podeValidar(usuario, livro)) {
            executarValidacao(usuario, livro);
        }

        if (proximoValidador != null) {
            proximoValidador.validar(usuario, livro);
        }
    }

    protected abstract boolean podeValidar(Usuario usuario, Livro livro);
    protected abstract void executarValidacao(Usuario usuario, Livro livro) throws Exception;
}

/**
 * Validador: Verifica se o livro está disponível
 */
class ValidadorDisponibilidade extends ValidadorEmprestimo {
    @Override
    protected boolean podeValidar(Usuario usuario, Livro livro) {
        return true; // Sempre deve verificar disponibilidade
    }

    @Override
    protected void executarValidacao(Usuario usuario, Livro livro) throws Exception {
        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new Exception("❌ Livro indisponível no momento. Quantidade disponível: " + livro.getQuantidadeDisponivel());
        }
    }
}

/**
 * Validador: Verifica se o usuário já possui o mesmo livro
 */
class ValidadorLivroDuplicado extends ValidadorEmprestimo {
    private final br.ufu.poo2.biblioteca.service.EmprestimoService emprestimoService;

    public ValidadorLivroDuplicado(br.ufu.poo2.biblioteca.service.EmprestimoService emprestimoService) {
        this.emprestimoService = emprestimoService;
    }

    @Override
    protected boolean podeValidar(Usuario usuario, Livro livro) {
        return true; // Sempre deve verificar duplicação
    }

    @Override
    protected void executarValidacao(Usuario usuario, Livro livro) throws Exception {
        boolean jaTemLivro = emprestimoService.listarEmprestimosPorUsuario(usuario.getId())
            .stream()
            .anyMatch(emp -> emp.getLivro().getId().equals(livro.getId()));

        if (jaTemLivro) {
            throw new Exception("⚠️ Você já possui este livro emprestado! É necessário devolvê-lo antes de fazer um novo empréstimo.");
        }
    }
}

/**
 * Validador: Verifica limite de empréstimos por usuário
 */
class ValidadorLimiteEmprestimos extends ValidadorEmprestimo {
    private final br.ufu.poo2.biblioteca.service.EmprestimoService emprestimoService;

    public ValidadorLimiteEmprestimos(br.ufu.poo2.biblioteca.service.EmprestimoService emprestimoService) {
        this.emprestimoService = emprestimoService;
    }

    @Override
    protected boolean podeValidar(Usuario usuario, Livro livro) {
        return true; // Sempre deve verificar limite
    }

    @Override
    protected void executarValidacao(Usuario usuario, Livro livro) throws Exception {
        int emprestimosAtivos = emprestimoService.listarEmprestimosPorUsuario(usuario.getId()).size();
        int limiteMaximo = getLimiteParaTipoUsuario(usuario);

        if (emprestimosAtivos >= limiteMaximo) {
            throw new Exception("📚 Limite de empréstimos atingido! Você pode ter no máximo " + limiteMaximo + " livros emprestados.");
        }
    }

    private int getLimiteParaTipoUsuario(Usuario usuario) {
        switch (usuario.getTipoUsuario()) {
            case Estudante: return 3; // Estudantes: máximo 3 livros
            case Professor: return 5; // Professores: máximo 5 livros
            case Administrador: return 10; // Admins: máximo 10 livros
            default: return 1;
        }
    }
}

/**
 * Validador: Verifica se o usuário possui multas pendentes
 */
class ValidadorMultasPendentes extends ValidadorEmprestimo {
    private final br.ufu.poo2.biblioteca.service.MultaService multaService;

    public ValidadorMultasPendentes(br.ufu.poo2.biblioteca.service.MultaService multaService) {
        this.multaService = multaService;
    }

    @Override
    protected boolean podeValidar(Usuario usuario, Livro livro) {
        return true; // Sempre deve verificar multas
    }

    @Override
    protected void executarValidacao(Usuario usuario, Livro livro) throws Exception {
        boolean temMultasPendentes = multaService.listaMultasPorUsuario(usuario.getId())
            .stream()
            .anyMatch(multa -> {
                multa.atualizarEstado();
                return !"PAGA".equals(multa.getEstadoMultaString()) &&
                       !"ABSOLVIDA".equals(multa.getEstadoMultaString());
            });

        if (temMultasPendentes) {
            throw new Exception("⚠️ Você possui multas pendentes! Quite suas multas antes de fazer novos empréstimos.");
        }
    }
}

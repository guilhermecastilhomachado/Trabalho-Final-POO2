package br.ufu.poo2.biblioteca.service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import br.ufu.poo2.biblioteca.model.Emprestimo;
import br.ufu.poo2.biblioteca.model.Usuario;
import br.ufu.poo2.biblioteca.repository.EmprestimoRepository;

@Service
public class EmprestimoService {
    private final EmprestimoRepository emprestimoRepository;

    @Value("${biblioteca.calendario.aviso-dias:1}")
    private int diasAviso;

    public EmprestimoService(EmprestimoRepository emprestimoRepository) {
        this.emprestimoRepository = emprestimoRepository;
    }

    public Emprestimo findById(Long id) {
        return emprestimoRepository.findById(id).orElse(null);
    }

    public Emprestimo buscarPorId(Long id) {
        return emprestimoRepository.findById(id).orElse(null);
    }

    public List<Emprestimo> listarEmprestimos() {
        return emprestimoRepository.findAll();
    }

    public void deleteEmprestimo(Emprestimo emprestimo) {
        emprestimoRepository.delete(emprestimo);
    }

    public void saveEmprestimo(Emprestimo emprestimo) {
        emprestimoRepository.save(emprestimo);
    }

    public List<Emprestimo> listarEmprestimosPorUsuario(Long id) {
        return emprestimoRepository.findByUsuarioId(id);
    }

    /**
     * ✅ CORRIGIDO: Buscar empréstimos que vencem em breve (baseado na data de empréstimo + prazo)
     */
    public List<Emprestimo> buscarEmprestimosVencendoEm1Dia(Usuario usuario) {
        Calendar cal = Calendar.getInstance();
        Date hoje = cal.getTime();

        cal.add(Calendar.DAY_OF_MONTH, diasAviso);
        Date dataLimite = cal.getTime();

        return emprestimoRepository.findEmprestimosVencendoByUsuario(usuario, hoje, dataLimite);
    }

    /**
     * Verificar se usuário já possui empréstimo ativo do livro (anti-duplicação)
     */
    public boolean usuarioJaPossuiLivro(Usuario usuario, Long livroId) {
        List<Emprestimo> emprestimosAtivos = emprestimoRepository.findEmprestimoAtivoByUsuarioAndLivro(usuario, livroId);
        return !emprestimosAtivos.isEmpty();
    }

    /**
     * Buscar empréstimos por período (para calendário)
     */
    public List<Emprestimo> buscarEmprestimosPorPeriodo(Date inicio, Date fim) {
        return emprestimoRepository.findEmprestimosByPeriodo(inicio, fim);
    }

    /**
     * Buscar empréstimos de um usuário por período (para calendário)
     */
    public List<Emprestimo> buscarEmprestimosPorUsuarioEPeriodo(Usuario usuario, Date inicio, Date fim) {
        return emprestimoRepository.findEmprestimosByUsuarioAndPeriodo(usuario, inicio, fim);
    }

    /**
     * ✅ CORRIGIDO: Contar empréstimos ativos
     */
    public long contarEmprestimosAtivos() {
        return emprestimoRepository.countEmprestimosAtivos();
    }

    /**
     * ✅ CORRIGIDO: Contar empréstimos vencidos
     */
    public long contarEmprestimosVencidos() {
        return emprestimoRepository.countEmprestimosVencidos(new Date());
    }

    /**
     * Contar empréstimos de hoje
     */
    public long contarEmprestimosHoje() {
        return emprestimoRepository.countEmprestimosHoje();
    }

    /**
     * Contar empréstimos ativos por usuário
     */
    public long contarEmprestimosAtivosPorUsuario(Usuario usuario) {
        return emprestimoRepository.countEmprestimosAtivosByUsuario(usuario);
    }

    /**
     * ✅ CORRIGIDO: Contar empréstimos vencidos por usuário
     */
    public long contarEmprestimosVencidosPorUsuario(Usuario usuario) {
        return emprestimoRepository.countEmprestimosVencidosByUsuario(usuario, new Date());
    }

    /**
     * Contar empréstimos de hoje por usuário
     */
    public long contarEmprestimosHojePorUsuario(Usuario usuario) {
        return emprestimoRepository.countEmprestimosHojeByUsuario(usuario);
    }
}

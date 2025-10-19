package br.ufu.poo2.biblioteca.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.ufu.poo2.biblioteca.model.Emprestimo;
import br.ufu.poo2.biblioteca.model.Usuario;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    List<Emprestimo> findByUsuarioId(Long id);

    // ✅ CORRIGIDAS: Queries para o calendário usando apenas campos existentes
    @Query("SELECT e FROM Emprestimo e WHERE e.dataEmprestimo BETWEEN :inicio AND :fim OR e.dataDevolucao BETWEEN :inicio AND :fim")
    List<Emprestimo> findEmprestimosByPeriodo(@Param("inicio") Date inicio, @Param("fim") Date fim);

    @Query("SELECT e FROM Emprestimo e WHERE e.usuario = :usuario AND (e.dataEmprestimo BETWEEN :inicio AND :fim OR e.dataDevolucao BETWEEN :inicio AND :fim)")
    List<Emprestimo> findEmprestimosByUsuarioAndPeriodo(@Param("usuario") Usuario usuario, @Param("inicio") Date inicio, @Param("fim") Date fim);

    // Queries para estatísticas
    @Query("SELECT COUNT(e) FROM Emprestimo e WHERE e.dataDevolucao IS NULL")
    long countEmprestimosAtivos();

    @Query("SELECT COUNT(e) FROM Emprestimo e WHERE e.dataDevolucao IS NULL AND e.dataEmprestimo < :hoje")
    long countEmprestimosVencidos(@Param("hoje") Date hoje);

    @Query("SELECT COUNT(e) FROM Emprestimo e WHERE DATE(e.dataEmprestimo) = CURRENT_DATE")
    long countEmprestimosHoje();

    @Query("SELECT COUNT(e) FROM Emprestimo e WHERE e.usuario = :usuario AND e.dataDevolucao IS NULL")
    long countEmprestimosAtivosByUsuario(@Param("usuario") Usuario usuario);

    @Query("SELECT COUNT(e) FROM Emprestimo e WHERE e.usuario = :usuario AND e.dataDevolucao IS NULL AND e.dataEmprestimo < :hoje")
    long countEmprestimosVencidosByUsuario(@Param("usuario") Usuario usuario, @Param("hoje") Date hoje);

    @Query("SELECT COUNT(e) FROM Emprestimo e WHERE e.usuario = :usuario AND DATE(e.dataEmprestimo) = CURRENT_DATE")
    long countEmprestimosHojeByUsuario(@Param("usuario") Usuario usuario);

    // ✅ CORRIGIDA: Query para empréstimos vencendo em breve
    @Query("SELECT e FROM Emprestimo e WHERE e.usuario = :usuario AND e.dataDevolucao IS NULL AND e.dataEmprestimo BETWEEN :dataInicio AND :dataLimite")
    List<Emprestimo> findEmprestimosVencendoByUsuario(@Param("usuario") Usuario usuario, @Param("dataInicio") Date dataInicio, @Param("dataLimite") Date dataLimite);

    // Verificar duplicação de empréstimos
    @Query("SELECT e FROM Emprestimo e WHERE e.usuario = :usuario AND e.livro.id = :livroId AND e.dataDevolucao IS NULL")
    List<Emprestimo> findEmprestimoAtivoByUsuarioAndLivro(@Param("usuario") Usuario usuario, @Param("livroId") Long livroId);
}

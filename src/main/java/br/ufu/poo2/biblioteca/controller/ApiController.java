package br.ufu.poo2.biblioteca.controller;

import br.ufu.poo2.biblioteca.model.Emprestimo;
import br.ufu.poo2.biblioteca.model.Livro;
import br.ufu.poo2.biblioteca.model.Usuario;
import br.ufu.poo2.biblioteca.service.EmprestimoService;
import br.ufu.poo2.biblioteca.service.LivroService;
import br.ufu.poo2.biblioteca.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private EmprestimoService emprestimoService;

    @Autowired
    private LivroService livroService;

    @Autowired
    private UsuarioService usuarioService;

    /**
     * 📅 API para buscar empréstimos do usuário atual para o calendário
     */
    @GetMapping("/emprestimos/usuario/atual")
    public ResponseEntity<List<Emprestimo>> getEmprestimosUsuarioAtual(Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.ok(List.of());
            }

            String email = authentication.getName();
            Usuario usuario = usuarioService.findByEmail(email);

            if (usuario != null) {
                List<Emprestimo> emprestimos = emprestimoService.listarEmprestimos();
                // Filtrar empréstimos do usuário atual
                List<Emprestimo> emprestimosUsuario = emprestimos.stream()
                    .filter(emp -> emp.getUsuario().getId().equals(usuario.getId()))
                    .toList();
                return ResponseEntity.ok(emprestimosUsuario);
            }

            return ResponseEntity.ok(List.of());
        } catch (Exception e) {
            System.err.println("❌ Erro ao buscar empréstimos do usuário: " + e.getMessage());
            return ResponseEntity.ok(List.of());
        }
    }

    /**
     * 📚 API para buscar detalhes de um livro específico
     */
    @GetMapping("/livros/{id}")
    public ResponseEntity<Livro> getLivro(@PathVariable Long id) {
        try {
            Livro livro = livroService.findById(id);
            if (livro != null) {
                return ResponseEntity.ok(livro);
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            System.err.println("❌ Erro ao buscar livro: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 📊 API para estatísticas do sistema
     */
    @GetMapping("/estatisticas")
    public ResponseEntity<EstatisticasDto> getEstatisticas(Authentication authentication) {
        try {
            EstatisticasDto stats = new EstatisticasDto();

            // Estatísticas gerais
            stats.setTotalLivros(livroService.listarLivros().size());
            stats.setTotalUsuarios(usuarioService.listarUsuarios().size());

            if (authentication != null && authentication.isAuthenticated()) {
                String email = authentication.getName();
                Usuario usuario = usuarioService.findByEmail(email);

                if (usuario != null) {
                    List<Emprestimo> todosEmprestimos = emprestimoService.listarEmprestimos();
                    List<Emprestimo> emprestimosUsuario = todosEmprestimos.stream()
                        .filter(emp -> emp.getUsuario().getId().equals(usuario.getId()))
                        .toList();

                    stats.setEmprestimosAtivos(emprestimosUsuario.size());

                    // Calcular vencimentos próximos e vencidos
                    long agora = System.currentTimeMillis();
                    long doisDias = 2 * 24 * 60 * 60 * 1000L;

                    int proximosVencimentos = 0;
                    int vencidos = 0;

                    for (Emprestimo emp : emprestimosUsuario) {
                        if (emp.getDataDevolucao() != null) {
                            long tempoRestante = emp.getDataDevolucao().getTime() - agora;
                            if (tempoRestante < 0) {
                                vencidos++;
                            } else if (tempoRestante <= doisDias) {
                                proximosVencimentos++;
                            }
                        }
                    }

                    stats.setProximosVencimentos(proximosVencimentos);
                    stats.setEmprestimosVencidos(vencidos);
                }
            }

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            System.err.println("❌ Erro ao buscar estatísticas: " + e.getMessage());
            return ResponseEntity.ok(new EstatisticasDto());
        }
    }

    /**
     * 🔍 API para buscar livros com filtros
     */
    @GetMapping("/livros/buscar")
    public ResponseEntity<List<Livro>> buscarLivros(
            @RequestParam(required = false) String termo,
            @RequestParam(required = false) String categoria) {
        try {
            List<Livro> livros = livroService.listarLivros();

            if (termo != null && !termo.trim().isEmpty()) {
                String termoBusca = termo.toLowerCase().trim();
                livros = livros.stream()
                    .filter(l ->
                        l.getTitulo().toLowerCase().contains(termoBusca) ||
                        l.getAutor().toLowerCase().contains(termoBusca) ||
                        (l.getCategoria() != null && l.getCategoria().toLowerCase().contains(termoBusca))
                    )
                    .toList();
            }

            if (categoria != null && !categoria.trim().isEmpty() && !"todas".equalsIgnoreCase(categoria)) {
                livros = livros.stream()
                    .filter(l -> categoria.equalsIgnoreCase(l.getCategoria()))
                    .toList();
            }

            return ResponseEntity.ok(livros);
        } catch (Exception e) {
            System.err.println("❌ Erro ao buscar livros: " + e.getMessage());
            return ResponseEntity.ok(List.of());
        }
    }

    /**
     * DTO para estatísticas do sistema
     */
    public static class EstatisticasDto {
        private long totalLivros = 0;
        private long totalUsuarios = 0;
        private int emprestimosAtivos = 0;
        private int proximosVencimentos = 0;
        private int emprestimosVencidos = 0;

        // Getters e Setters
        public long getTotalLivros() { return totalLivros; }
        public void setTotalLivros(long totalLivros) { this.totalLivros = totalLivros; }

        public long getTotalUsuarios() { return totalUsuarios; }
        public void setTotalUsuarios(long totalUsuarios) { this.totalUsuarios = totalUsuarios; }

        public int getEmprestimosAtivos() { return emprestimosAtivos; }
        public void setEmprestimosAtivos(int emprestimosAtivos) { this.emprestimosAtivos = emprestimosAtivos; }

        public int getProximosVencimentos() { return proximosVencimentos; }
        public void setProximosVencimentos(int proximosVencimentos) { this.proximosVencimentos = proximosVencimentos; }

        public int getEmprestimosVencidos() { return emprestimosVencidos; }
        public void setEmprestimosVencidos(int emprestimosVencidos) { this.emprestimosVencidos = emprestimosVencidos; }
    }
}

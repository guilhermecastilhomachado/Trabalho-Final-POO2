package br.ufu.poo2.biblioteca.controller;

import br.ufu.poo2.biblioteca.model.Emprestimo;
import br.ufu.poo2.biblioteca.model.Usuario;
import br.ufu.poo2.biblioteca.model.TipoUsuario;
import br.ufu.poo2.biblioteca.service.EmprestimoService;
import br.ufu.poo2.biblioteca.service.CalendarioService;
import br.ufu.poo2.biblioteca.service.UsuarioService;
import br.ufu.poo2.biblioteca.dto.EventoCalendarioDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controller para funcionalidades do calendário
 * Implementa padrão MVC
 */
@Controller
@RequestMapping("/calendario")
public class CalendarioController {

    @Autowired
    private CalendarioService calendarioService;

    @Autowired
    private EmprestimoService emprestimoService;

    @Autowired
    private UsuarioService usuarioService;

    /**
     * Exibe a página do calendário
     */
    @GetMapping
    public String calendario(Model model, Authentication authentication) {
        if (authentication != null) {
            Usuario usuario = usuarioService.findByEmail(authentication.getName());
            if (usuario != null) {
                model.addAttribute("usuario", usuario);
                // Verificar se há avisos de vencimento
                List<Emprestimo> emprestimosVencendo = emprestimoService.buscarEmprestimosVencendoEm1Dia(usuario);
                model.addAttribute("emprestimosVencendo", emprestimosVencendo);
                model.addAttribute("temAvisos", !emprestimosVencendo.isEmpty());
            }
        }
        return "calendario";
    }

    /**
     * API REST para buscar eventos do calendário
     */
    @GetMapping("/eventos")
    @ResponseBody
    public ResponseEntity<List<EventoCalendarioDTO>> buscarEventos(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end,
            Authentication authentication) {

        Usuario usuario = null;
        if (authentication != null) {
            usuario = usuarioService.findByEmail(authentication.getName());
        }

        LocalDate dataInicio = start != null ? LocalDate.parse(start) : LocalDate.now().minusMonths(1);
        LocalDate dataFim = end != null ? LocalDate.parse(end) : LocalDate.now().plusMonths(1);

        List<EventoCalendarioDTO> eventos = calendarioService.buscarEventosCalendario(usuario, dataInicio, dataFim);
        return ResponseEntity.ok(eventos);
    }

    /**
     * API para buscar avisos de vencimento
     */
    @GetMapping("/avisos")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> buscarAvisos(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.ok(Map.of("avisos", List.of(), "temAvisos", false));
        }
        Usuario usuario = usuarioService.findByEmail(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.ok(Map.of("avisos", List.of(), "temAvisos", false));
        }
        List<Emprestimo> emprestimosVencendo = emprestimoService.buscarEmprestimosVencendoEm1Dia(usuario);
        return ResponseEntity.ok(Map.of(
                "avisos", emprestimosVencendo,
                "temAvisos", !emprestimosVencendo.isEmpty(),
                "total", emprestimosVencendo.size()
        ));
    }

    /**
     * Buscar detalhes de um empréstimo específico
     */
    @GetMapping("/emprestimo/{id}")
    @ResponseBody
    public ResponseEntity<Emprestimo> detalheEmprestimo(@PathVariable Long id, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Usuario usuario = usuarioService.findByEmail(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Emprestimo emprestimo = emprestimoService.buscarPorId(id);
        if (emprestimo == null) {
            return ResponseEntity.notFound().build();
        }
        // Verificar se o usuário tem permissão para ver este empréstimo
        if (!(usuario.getTipoUsuario() == TipoUsuario.Administrador) &&
                !emprestimo.getUsuario().getId().equals(usuario.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(emprestimo);
    }
}

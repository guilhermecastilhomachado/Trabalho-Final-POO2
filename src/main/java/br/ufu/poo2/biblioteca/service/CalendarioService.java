package br.ufu.poo2.biblioteca.service;

import br.ufu.poo2.biblioteca.dto.EventoCalendarioDTO;
import br.ufu.poo2.biblioteca.model.Emprestimo;
import br.ufu.poo2.biblioteca.model.Usuario;
import br.ufu.poo2.biblioteca.model.TipoUsuario;
import br.ufu.poo2.biblioteca.repository.EmprestimoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Service para funcionalidades do calendário
 * Implementa padrão Service Layer
 */
@Service
public class CalendarioService {

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Value("${biblioteca.calendario.aviso-dias:1}")
    private int diasAviso;

    /**
     * Buscar eventos do calendário para um usuário específico ou todos (se admin)
     */
    public List<EventoCalendarioDTO> buscarEventosCalendario(Usuario usuario, LocalDate dataInicio, LocalDate dataFim) {
        List<EventoCalendarioDTO> eventos = new ArrayList<>();

        Date inicio = Date.from(dataInicio.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date fim = Date.from(dataFim.atStartOfDay(ZoneId.systemDefault()).toInstant());

        List<Emprestimo> emprestimos;

        if (usuario != null && usuario.getTipoUsuario() == TipoUsuario.Administrador) {
            // Admin vê todos os empréstimos
            emprestimos = emprestimoRepository.findEmprestimosByPeriodo(inicio, fim);
        } else if (usuario != null) {
            // Usuário comum vê apenas seus empréstimos
            emprestimos = emprestimoRepository.findEmprestimosByUsuarioAndPeriodo(usuario, inicio, fim);
        } else {
            // Usuário não logado não vê nada
            return eventos;
        }

        for (Emprestimo emprestimo : emprestimos) {
            // Evento de empréstimo
            EventoCalendarioDTO eventoEmprestimo = criarEventoEmprestimo(emprestimo);
            eventos.add(eventoEmprestimo);

            // Evento de devolução (na verdade, prazo de devolução)
            EventoCalendarioDTO eventoDevolucao = criarEventoDevolucao(emprestimo);
            eventos.add(eventoDevolucao);

            // Verificar se precisa de aviso de vencimento
            if (precisaAvisoVencimento(emprestimo)) {
                EventoCalendarioDTO eventoAviso = criarEventoAviso(emprestimo);
                eventos.add(eventoAviso);
            }
        }

        return eventos;
    }

    /** Criar evento de empréstimo */
    private EventoCalendarioDTO criarEventoEmprestimo(Emprestimo emprestimo) {
        EventoCalendarioDTO evento = new EventoCalendarioDTO();
        evento.setId("emp_" + emprestimo.getId());
        evento.setTitle("📚 " + emprestimo.getLivro().getTitulo());
        evento.setStart(emprestimo.getDataEmprestimo());
        evento.setColor("#28a745"); // Verde para empréstimos
        evento.setTextColor("#ffffff");
        evento.setDescription("Empréstimo realizado por: " + emprestimo.getUsuario().getNome());
        evento.setType("emprestimo");
        evento.setEmprestimoId(emprestimo.getId());
        return evento;
    }

    /** Criar evento de devolução (na verdade, prazo de devolução) */
    private EventoCalendarioDTO criarEventoDevolucao(Emprestimo emprestimo) {
        EventoCalendarioDTO evento = new EventoCalendarioDTO();
        evento.setId("dev_" + emprestimo.getId());

        // Prazo de devolução - usar data de empréstimo + prazo configurado no livro
        Date dataPrazo = calcularDataPrazo(emprestimo);
        evento.setTitle("📅 Prazo: " + emprestimo.getLivro().getTitulo());
        evento.setStart(dataPrazo);

        // Verificar se está vencido
        if (new Date().after(dataPrazo)) {
            evento.setColor("#dc3545"); // Vermelho para vencidos
            evento.setTitle("⚠️ VENCIDO: " + emprestimo.getLivro().getTitulo());
        } else {
            evento.setColor("#ffc107"); // Amarelo para prazos
        }

        evento.setTextColor("#ffffff");
        evento.setDescription("Usuário: " + emprestimo.getUsuario().getNome());
        evento.setType("devolucao");
        evento.setEmprestimoId(emprestimo.getId());
        return evento;
    }

    /** Criar evento de aviso de vencimento */
    private EventoCalendarioDTO criarEventoAviso(Emprestimo emprestimo) {
        EventoCalendarioDTO evento = new EventoCalendarioDTO();
        evento.setId("aviso_" + emprestimo.getId());
        evento.setTitle("🔔 AVISO: " + emprestimo.getLivro().getTitulo());

        // Aviso um dia antes do vencimento
        Date dataPrazo = calcularDataPrazo(emprestimo);
        LocalDate dataAviso = dataPrazo.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .minusDays(diasAviso);

        evento.setStart(Date.from(dataAviso.atStartOfDay(ZoneId.systemDefault()).toInstant()));
        evento.setColor("#ff6b35"); // Laranja para avisos
        evento.setTextColor("#ffffff");
        evento.setDescription("⚠️ ATENÇÃO: Este livro deve ser devolvido amanhã!");
        evento.setType("aviso");
        evento.setEmprestimoId(emprestimo.getId());
        return evento;
    }

    /** Calcular data de prazo baseada no tipo de empréstimo */
    private Date calcularDataPrazo(Emprestimo emprestimo) {
        // Obter prazo do livro (em dias)
        int prazo = emprestimo.getLivro().getPrazoEmprestimoDias();
        // Se for professor, multiplicar por 3
        if (emprestimo.getClass().getSimpleName().contains("Professor")) {
            prazo *= 3;
        }
        // Calcular data de vencimento
        LocalDate dataEmprestimo = emprestimo.getDataEmprestimo().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate dataVencimento = dataEmprestimo.plusDays(prazo);
        return Date.from(dataVencimento.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /** Verificar se precisa criar aviso de vencimento */
    private boolean precisaAvisoVencimento(Emprestimo emprestimo) {
        if (emprestimo.getDataDevolucao() != null) {
            return false; // Já foi devolvido
        }
        LocalDate hoje = LocalDate.now();
        Date dataPrazo = calcularDataPrazo(emprestimo);
        LocalDate dataVencimento = dataPrazo.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        LocalDate dataAviso = dataVencimento.minusDays(diasAviso);
        return !hoje.isAfter(dataVencimento) && !hoje.isBefore(dataAviso);
    }

    /** Buscar estatísticas do calendário */
    public CalendarioEstatisticasDTO buscarEstatisticas(Usuario usuario) {
        CalendarioEstatisticasDTO stats = new CalendarioEstatisticasDTO();
        if (usuario != null && usuario.getTipoUsuario() == TipoUsuario.Administrador) {
            // Estatísticas completas para admin
            stats.setTotalEmprestimosAtivos(emprestimoRepository.countEmprestimosAtivos());
            stats.setTotalEmprestimosVencidos(emprestimoRepository.countEmprestimosVencidos(new Date()));
            stats.setTotalEmprestimosHoje(emprestimoRepository.countEmprestimosHoje());
        } else if (usuario != null) {
            // Estatísticas do usuário
            stats.setTotalEmprestimosAtivos(emprestimoRepository.countEmprestimosAtivosByUsuario(usuario));
            stats.setTotalEmprestimosVencidos(emprestimoRepository.countEmprestimosVencidosByUsuario(usuario, new Date()));
            stats.setTotalEmprestimosHoje(emprestimoRepository.countEmprestimosHojeByUsuario(usuario));
        }
        return stats;
    }

    /** DTO para estatísticas do calendário */
    public static class CalendarioEstatisticasDTO {
        private long totalEmprestimosAtivos;
        private long totalEmprestimosVencidos;
        private long totalEmprestimosHoje;
        public long getTotalEmprestimosAtivos() { return totalEmprestimosAtivos; }
        public void setTotalEmprestimosAtivos(long totalEmprestimosAtivos) { this.totalEmprestimosAtivos = totalEmprestimosAtivos; }
        public long getTotalEmprestimosVencidos() { return totalEmprestimosVencidos; }
        public void setTotalEmprestimosVencidos(long totalEmprestimosVencidos) { this.totalEmprestimosVencidos = totalEmprestimosVencidos; }
        public long getTotalEmprestimosHoje() { return totalEmprestimosHoje; }
        public void setTotalEmprestimosHoje(long totalEmprestimosHoje) { this.totalEmprestimosHoje = totalEmprestimosHoje; }
    }
}

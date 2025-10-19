package br.ufu.poo2.biblioteca.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufu.poo2.biblioteca.decorator.CalculaPagamentoDecorator;
import br.ufu.poo2.biblioteca.decorator.MultaDecorator;
import br.ufu.poo2.biblioteca.dto.EmprestimoForm;
import br.ufu.poo2.biblioteca.factory.FabricanteEstudante;
import br.ufu.poo2.biblioteca.model.Emprestimo;
import br.ufu.poo2.biblioteca.model.EmprestimoEstudante;
import br.ufu.poo2.biblioteca.model.EmprestimoProfessor;
import br.ufu.poo2.biblioteca.model.Livro;
import br.ufu.poo2.biblioteca.model.Multa;
import br.ufu.poo2.biblioteca.model.TipoUsuario;
import br.ufu.poo2.biblioteca.model.Usuario;
import br.ufu.poo2.biblioteca.service.EmprestimoService;
import br.ufu.poo2.biblioteca.service.LivroService;
import br.ufu.poo2.biblioteca.service.MultaService;
import br.ufu.poo2.biblioteca.service.UsuarioService;

@Controller
@RequestMapping("/emprestimos")
public class EmprestimoController {
    @Autowired
    private EmprestimoService emprestimoService;

    @Autowired
    private MultaService multaService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private LivroService livroService;

    @Autowired
    private FabricanteEstudante fabricanteEstudante;

    @GetMapping
    public String listarEmprestimos(Model model) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username = userDetails.getUsername();
        Usuario usuario = usuarioService.findByEmail(username);

        List<Emprestimo> emprestimos;
        if (usuario.getTipoUsuario().equals(TipoUsuario.Administrador)) {
            emprestimos = emprestimoService.listarEmprestimos();
            // Para admin, não mostrar formulário de adicionar empréstimo
            model.addAttribute("isAdmin", true);
        } else {
            emprestimos = emprestimoService.listarEmprestimosPorUsuario(usuario.getId());
            model.addAttribute("isAdmin", false);
        }

        model.addAttribute("emprestimos", emprestimos);
        model.addAttribute("usuario", usuario);

        // Só adicionar formulário se não for admin
        if (!usuario.getTipoUsuario().equals(TipoUsuario.Administrador)) {
            Emprestimo emprestimo = new EmprestimoEstudante();
            emprestimo.setUsuario(fabricanteEstudante.criarUsuario(null, null, null));
            Livro livro = new Livro();
            emprestimo.setLivro(livro);
            model.addAttribute("emprestimo", emprestimo);
            model.addAttribute("isEdit", false);
        }

        return "emprestimos";
    }

    @GetMapping("/edit/{id}")
    public String mostrarFormularioDeEdicao(@PathVariable Long id, Model model) {
        List<Emprestimo> emprestimos = emprestimoService.listarEmprestimos();
        Emprestimo emprestimo = emprestimoService.findById(id);
        model.addAttribute("emprestimos", emprestimos);
        model.addAttribute("emprestimo", emprestimo);
        model.addAttribute("isEdit", true);
        return "emprestimos";
    }

    @GetMapping("/delete/{id}")
    public String deletarEmprestimo(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Emprestimo emprestimo = emprestimoService.findById(id);
        emprestimoService.deleteEmprestimo(emprestimo);
        redirectAttributes.addFlashAttribute("message", "Empréstimo deletado com sucesso!");
        return "redirect:/emprestimos";
    }

    @PostMapping
    public String adicionarOuAtualizarEmprestimo(
            @Valid @ModelAttribute("emprestimo") EmprestimoForm form, Authentication authentication,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        String tipoEmprestimo = form.getTipoEmprestimo();

        if (authentication != null) {
            for (GrantedAuthority authority : authentication.getAuthorities()) {
                String role = authority.getAuthority();
                if (role.equals("ROLE_Estudante")) {
                    tipoEmprestimo = "Estudante";
                } else if (role.equals("ROLE_Professor")) {
                    tipoEmprestimo = "Professor";
                }
            }
        }

        if (result.hasErrors()) {
            return "emprestimos";
        }

        Emprestimo emprestimo;
        switch (tipoEmprestimo) {
            case "Estudante":
                emprestimo = new EmprestimoEstudante();
                break;
            case "Professor":
                emprestimo = new EmprestimoProfessor();
                break;
            default:
                throw new IllegalArgumentException("Tipo de empréstimo inválido");
        }

        emprestimo.setId(form.getId());
        Usuario usuario = usuarioService.findById(form.getUsuarioId());
        emprestimo.setUsuario(usuario);
        Livro livro = livroService.findById(form.getLivroId());
        emprestimo.setLivro(livro);
        emprestimo.setDataEmprestimo(form.getDataEmprestimo());
        emprestimo.setDataDevolucao(form.getDataDevolucao());
        emprestimoService.saveEmprestimo(emprestimo);

        String successMessage = emprestimo.getId() == null ? "Empréstimo adicionado com sucesso!"
                : "Empréstimo atualizado com sucesso!";
        redirectAttributes.addFlashAttribute("message", successMessage);
        return "redirect:/emprestimos";
    }

    @GetMapping("/emprestar/livro/{id}")
    public String emprestarLivro(@PathVariable Long id, RedirectAttributes redirectAttributes,
            Authentication authentication) {

        Livro livro = livroService.findById(id);
        Usuario usuarioAtual = usuarioService.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName());

        // ✅ VALIDAÇÃO ANTI-DUPLICAÇÃO: Verificar se usuário já possui este livro
        if (emprestimoService.usuarioJaPossuiLivro(usuarioAtual, livro.getId())) {
            redirectAttributes.addFlashAttribute("error",
                "⚠️ ATENÇÃO: Você já possui este livro emprestado! " +
                "📚 É necessário devolvê-lo antes de fazer um novo empréstimo do mesmo título. " +
                "🔄 Consulte seus empréstimos ativos na página 'Meus Empréstimos'.");
            return "redirect:/livros";
        }

        // Verificar se há livros disponíveis
        if (livro.getQuantidadeDisponivel() <= 0) {
            redirectAttributes.addFlashAttribute("error",
                "📚 Este livro não está disponível no momento. " +
                "⏰ Tente novamente mais tarde ou consulte outros títulos.");
            return "redirect:/livros";
        }

        String tipoEmprestimo = null;
        if (authentication != null) {
            for (GrantedAuthority authority : authentication.getAuthorities()) {
                String role = authority.getAuthority();
                if (role.equals("ROLE_Estudante")) {
                    tipoEmprestimo = "Estudante";
                } else if (role.equals("ROLE_Professor")) {
                    tipoEmprestimo = "Professor";
                } else if (role.equals("ROLE_Administrador")) {
                    tipoEmprestimo = "Professor"; // Admin empresta como professor
                }
            }
        }

        if (tipoEmprestimo == null) {
            redirectAttributes.addFlashAttribute("error", "❌ Você não tem permissão para emprestar livros!");
            return "redirect:/livros";
        }

        Emprestimo emprestimo;
        switch (tipoEmprestimo) {
            case "Estudante":
                emprestimo = new EmprestimoEstudante();
                break;
            case "Professor":
                emprestimo = new EmprestimoProfessor();
                break;
            default:
                throw new IllegalArgumentException("Tipo de empréstimo inválido");
        }

        emprestimo.setUsuario(usuarioAtual);
        emprestimo.setLivro(livro);
        emprestimo.defineDatas();

        try {
            emprestimo.rotinaEmprestimo();
            livroService.saveLivro(livro);
            emprestimoService.saveEmprestimo(emprestimo);

            redirectAttributes.addFlashAttribute("message",
                "✅ Livro emprestado com sucesso! " +
                "📚 Título: " + livro.getTitulo() + " | " +
                "📅 Devolução até: " + java.text.DateFormat.getDateInstance().format(emprestimo.getDataDevolucao()) + " | " +
                "📋 Consulte o calendário para acompanhar prazos.");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Erro ao processar empréstimo: " + e.getMessage());
            return "redirect:/livros";
        }

        return "redirect:/emprestimos";
    }

    @GetMapping("/devolver/{id}")
    public String devolverLivro(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Emprestimo emprestimo = emprestimoService.findById(id);
        CalculaPagamentoDecorator calculaPagamento = emprestimo;

        emprestimo.rotinaDevolucao();
        Livro livro = emprestimo.getLivro();
        livroService.saveLivro(livro);
        emprestimoService.deleteEmprestimo(emprestimo);

        Long dias_atraso = emprestimo.getDiasAtraso();
        if (dias_atraso > 0) {
            calculaPagamento = new MultaDecorator(emprestimo, dias_atraso.intValue());
        }

        if (calculaPagamento.calcularPagamento() > 0) {
            Multa multa = new Multa(calculaPagamento.calcularPagamento());
            multa.setUsuario(emprestimo.getUsuario());
            multa.setLivro(emprestimo.getLivro());
            multa.setDataEmprestimo(emprestimo.getDataEmprestimo());
            multa.setDataDevolucao(emprestimo.getDataDevolucao());
            multaService.saveMulta(multa);

            redirectAttributes.addFlashAttribute("warning",
                "📚 Livro devolvido! ⚠️ Multa gerada de R$ " +
                String.format("%.2f", calculaPagamento.calcularPagamento()) +
                " por " + dias_atraso + " dia(s) de atraso.");
        } else {
            redirectAttributes.addFlashAttribute("message",
                "✅ Livro devolvido com sucesso! " +
                "✨ Nenhuma multa aplicada. Obrigado por devolver no prazo!");
        }

        return "redirect:/emprestimos";
    }
}

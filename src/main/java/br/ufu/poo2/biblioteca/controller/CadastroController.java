package br.ufu.poo2.biblioteca.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufu.poo2.biblioteca.factory.FabricanteEstudante;
import br.ufu.poo2.biblioteca.factory.FabricanteProfessor;
import br.ufu.poo2.biblioteca.model.Usuario;
import br.ufu.poo2.biblioteca.service.UsuarioService;

import java.util.regex.Pattern;

/**
 * Controller para funcionalidades de cadastro
 * Implementa padrão MVC e Factory Method para criação de usuários
 */
@Controller
public class CadastroController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private FabricanteEstudante fabricanteEstudante;

    @Autowired
    private FabricanteProfessor fabricanteProfessor;

    private static final Pattern EMAIL_REGEX = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /** Exibir página de cadastro */
    @GetMapping("/cadastro")
    public String mostrarFormularioCadastro(Model model) {
        return "cadastro";
    }

    /**
     * Processar cadastro de novo usuário
     * ✅ NOVA FUNCIONALIDADE: Suporte para seleção entre Estudante e Professor + Validação de e-mail
     */
    @PostMapping("/cadastro")
    public String processarCadastro(
            @RequestParam String nome,
            @RequestParam String email,
            @RequestParam String senha,
            @RequestParam String confirmarSenha,
            @RequestParam String tipoUsuario,
            RedirectAttributes redirectAttributes,
            Model model) {

        try {
            // ✅ Validação: e-mail com formato válido
            if (email == null || !EMAIL_REGEX.matcher(email).matches()) {
                model.addAttribute("erro", "❌ Email inválido! Use um formato como 'usuario@dominio.com'.");
                return "cadastro";
            }

            // ✅ Validação: Verificar se senhas coincidem
            if (!senha.equals(confirmarSenha)) {
                model.addAttribute("erro", "❌ As senhas não coincidem! Por favor, verifique e tente novamente.");
                return "cadastro";
            }

            // ✅ Validação: Verificar se email já existe
            if (usuarioService.findByEmail(email) != null) {
                model.addAttribute("erro", "❌ Este email já está em uso! Tente fazer login ou use outro email.");
                return "cadastro";
            }

            // ✅ Validação: Verificar tipo de usuário válido
            if (!"ESTUDANTE".equals(tipoUsuario) && !"PROFESSOR".equals(tipoUsuario)) {
                model.addAttribute("erro", "❌ Tipo de usuário inválido! Selecione Estudante ou Professor.");
                return "cadastro";
            }

            // ✅ Usar Factory Method para criar usuário baseado no tipo selecionado
            Usuario novoUsuario;
            String senhaEncriptada = passwordEncoder.encode(senha);

            if ("ESTUDANTE".equals(tipoUsuario)) {
                novoUsuario = fabricanteEstudante.criarUsuario(nome, email, senhaEncriptada);
            } else {
                novoUsuario = fabricanteProfessor.criarUsuario(nome, email, senhaEncriptada);
            }

            // Salvar usuário no banco de dados
            usuarioService.saveUsuario(novoUsuario);

            // ✅ Mensagem de sucesso com redirect (FlashAttribute)
            redirectAttributes.addFlashAttribute("sucesso",
                "✅ Conta criada com sucesso! 🎉 Bem-vindo(a), " + nome +
                " | 🔑 Agora você pode fazer login com seu email e senha.");

            return "redirect:/login";

        } catch (Exception e) {
            model.addAttribute("erro",
                "❌ Erro interno do sistema: " + e.getMessage() +
                " | 🔧 Tente novamente ou entre em contato com o suporte.");
            return "cadastro";
        }
    }

    /** Página de sucesso do cadastro (opcional) */
    @GetMapping("/cadastro/sucesso")
    public String mostrarSucesso(Model model) {
        model.addAttribute("titulo", "✅ Cadastro Realizado com Sucesso!");
        model.addAttribute("mensagem",
            "🎉 Sua conta foi criada! 📚 Agora você pode acessar todo o acervo da Biblioteca UFU. 🔑 Faça login para começar a emprestar livros.");
        return "sucesso";
    }
}

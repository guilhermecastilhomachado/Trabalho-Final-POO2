package br.ufu.poo2.biblioteca.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import br.ufu.poo2.biblioteca.model.Livro;
import br.ufu.poo2.biblioteca.service.LivroService;

@Controller
@RequestMapping("/livros")
public class LivroController {
    @Autowired
    private LivroService livroService;

    @GetMapping
    public String listarLivros(Model model) {
        try {
            List<Livro> livros = livroService.listarLivros();
            System.out.println("✅ Carregando " + (livros != null ? livros.size() : 0) + " livros");

            // Garantir que a lista nunca seja null
            if (livros == null) {
                livros = List.of(); // Lista vazia em vez de null
            }

            model.addAttribute("livros", livros);
            model.addAttribute("livro", new Livro());
            model.addAttribute("isEdit", false);

            return "livros";
        } catch (Exception e) {
            System.err.println("❌ Erro ao carregar livros: " + e.getMessage());
            e.printStackTrace();

            // Em caso de erro, retornar lista vazia
            model.addAttribute("livros", List.of());
            model.addAttribute("livro", new Livro());
            model.addAttribute("isEdit", false);
            model.addAttribute("error", "Erro ao carregar livros. Tente novamente.");

            return "livros";
        }
    }

    @GetMapping("/edit/{id}")
    public String mostrarFormularioDeEdicao(@PathVariable Long id, Model model) {
        try {
            List<Livro> livros = livroService.listarLivros();
            Livro livro = livroService.findById(id);

            if (livros == null) {
                livros = List.of();
            }

            model.addAttribute("livros", livros);
            model.addAttribute("livro", livro != null ? livro : new Livro());
            model.addAttribute("isEdit", true);

            return "livros";
        } catch (Exception e) {
            System.err.println("❌ Erro ao carregar livro para edição: " + e.getMessage());
            return "redirect:/livros?error=Erro ao carregar livro para edição";
        }
    }

    @GetMapping("/delete/{id}")
    public String deletarLivro(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Livro livro = livroService.findById(id);
            if (livro != null) {
                livroService.deleteLivro(livro);
                redirectAttributes.addFlashAttribute("message", "Livro deletado com sucesso!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Livro não encontrado!");
            }
        } catch (Exception e) {
            System.err.println("❌ Erro ao deletar livro: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Erro ao deletar livro: " + e.getMessage());
        }
        return "redirect:/livros";
    }

    @PostMapping("/deletar")
    public String deletarLivroPost(@ModelAttribute("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Livro livro = livroService.findById(id);
            if (livro != null) {
                livroService.deleteLivro(livro);
                redirectAttributes.addFlashAttribute("message", "Livro deletado com sucesso!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Livro não encontrado!");
            }
        } catch (Exception e) {
            System.err.println("❌ Erro ao deletar livro: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Erro ao deletar livro: " + e.getMessage());
        }
        return "redirect:/livros";
    }

    @PostMapping("/salvar")
    public String salvarLivro(@Valid @ModelAttribute("livro") Livro livro,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {
        try {
            if (result.hasErrors()) {
                redirectAttributes.addFlashAttribute("error", "Dados inválidos. Verifique os campos obrigatórios.");
                return "redirect:/livros";
            }

            // Garantir que quantidadeTotal seja igual à quantidadeDisponivel para livros novos
            if (livro.getId() == null) {
                livro.setQuantidadeTotal(livro.getQuantidadeDisponivel());
            }

            livroService.saveLivro(livro);

            String mensagem = livro.getId() != null ? "Livro atualizado com sucesso!" : "Livro cadastrado com sucesso!";
            redirectAttributes.addFlashAttribute("message", mensagem);

        } catch (Exception e) {
            System.err.println("❌ Erro ao salvar livro: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Erro ao salvar livro: " + e.getMessage());
        }
        return "redirect:/livros";
    }

    @GetMapping("/info/{id}")
    public String informacoesLivro(@PathVariable Long id, Model model) {
        try {
            Livro livro = livroService.findById(id);
            if (livro != null) {
                model.addAttribute("livro", livro);
                return "info-livro"; // Template específico para informações
            } else {
                model.addAttribute("error", "Livro não encontrado!");
                return "redirect:/livros";
            }
        } catch (Exception e) {
            System.err.println("❌ Erro ao carregar informações do livro: " + e.getMessage());
            return "redirect:/livros?error=Erro ao carregar informações do livro";
        }
    }
}

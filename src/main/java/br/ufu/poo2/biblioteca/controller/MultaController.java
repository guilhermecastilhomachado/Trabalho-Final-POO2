package br.ufu.poo2.biblioteca.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufu.poo2.biblioteca.model.Multa;
import br.ufu.poo2.biblioteca.model.TipoUsuario;
import br.ufu.poo2.biblioteca.model.Usuario;
import br.ufu.poo2.biblioteca.service.MultaService;
import br.ufu.poo2.biblioteca.service.UsuarioService;
import br.ufu.poo2.biblioteca.strategy.PagamentoBoleto;
import br.ufu.poo2.biblioteca.strategy.PagamentoCartao;
import br.ufu.poo2.biblioteca.strategy.PagamentoPix;
import br.ufu.poo2.biblioteca.strategy.TiposPagamento;

@Controller
@RequestMapping("/multas")
public class MultaController {

    @Autowired
    private MultaService multaService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String listarMultas(Model model) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username = userDetails.getUsername(); // get the username of the logged-in user

        Usuario usuario = usuarioService.findByEmail(username);

        List<Multa> multas;
        boolean isAdmin = usuario.getTipoUsuario().equals(TipoUsuario.Administrador);
        if (isAdmin) {
            multas = multaService.listarMultas();
            // Processar multas vencidas automaticamente para admin
            multaService.processarMultasVencidas();
        } else {
            multas = multaService.listaMultasPorUsuario(usuario.getId());
        }

        // Atualizar estados e calcular valores atualizados para todas as multas
        for (Multa multa : multas) {
            multa.atualizarEstado();
            multa.calcularValorComJuros();
        }

        model.addAttribute("multas", multas);
        model.addAttribute("usuario", usuario);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("isEdit", false);
        return "multas";
    }

    @PostMapping("/pagar/{id}")
    public String pagarMulta(
            @PathVariable Long id,
            @RequestParam String pagamentoStrategy,
            RedirectAttributes redirectAttributes) {
        // Find the Multa by id
        Multa multa = multaService.findById(id);
        if (multa == null) {
            redirectAttributes.addFlashAttribute("error", "Multa n\u00e3o encontrada!");
            return "redirect:/multas";
        }

        try {
            // Atualizar estado e valor antes do pagamento
            multa.atualizarEstado();
            multa.calcularValorComJuros();

            TiposPagamento tipoPagamento = TiposPagamento.valueOf(pagamentoStrategy);

            switch (tipoPagamento) {
                case CARTAO:
                    multa.setPagamentoStrategy(new PagamentoCartao());
                    break;
                case BOLETO:
                    multa.setPagamentoStrategy(new PagamentoBoleto());
                    break;
                case PIX:
                    multa.setPagamentoStrategy(new PagamentoPix());
                    break;
                default:
                    break;
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "M\u00e9todo de pagamento inv\u00e1lido!");
        }

        boolean statusPagamento = multa.realizarPagamento();

        if (!statusPagamento) {
            redirectAttributes.addFlashAttribute("error", "Pagamento n\u00e3o realizado! Tente novamente mais tarde, ou utilize outra forma de pagamento.");
            return "redirect:/multas";
        }

        // Salvar multa com status atualizado ao inv\u00e9s de deletar
        multaService.saveMulta(multa);

        redirectAttributes.addFlashAttribute("message", "Multa paga com sucesso!");
        return "redirect:/multas";
    }

    // Nova funcionalidade: Absolver multa (apenas para admin)
    @PostMapping("/absolver/{id}")
    public String absolverMulta(
            @PathVariable Long id,
            @RequestParam(required = false) String observacoes,
            RedirectAttributes redirectAttributes) {

        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Usuario usuario = usuarioService.findByEmail(userDetails.getUsername());

        if (!usuario.getTipoUsuario().equals(TipoUsuario.Administrador)) {
            redirectAttributes.addFlashAttribute("error", "Apenas administradores podem absolver multas!");
            return "redirect:/multas";
        }

        try {
            multaService.absolverMulta(id, observacoes != null ? observacoes : "Absolvida pelo administrador");
            redirectAttributes.addFlashAttribute("message", "Multa absolvida com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao absolver multa: " + e.getMessage());
        }

        return "redirect:/multas";
    }

    // Nova funcionalidade: Visualizar detalhes da multa
    @GetMapping("/detalhes/{id}")
    public String verDetalhesMulta(@PathVariable Long id, Model model) {
        Multa multa = multaService.findById(id);
        if (multa == null) {
            model.addAttribute("error", "Multa n\u00e3o encontrada!");
            return "redirect:/multas";
        }

        multa.atualizarEstado();
        multa.calcularValorComJuros();

        String informacoesDetalhadas = multaService.getInformacoesDetalhadas(id);

        model.addAttribute("multa", multa);
        model.addAttribute("informacoesDetalhadas", informacoesDetalhadas);

        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Usuario usuario = usuarioService.findByEmail(userDetails.getUsername());
        model.addAttribute("isAdmin", usuario.getTipoUsuario().equals(TipoUsuario.Administrador));

        return "detalhes-multa"; // Nova p\u00e1gina para detalhes da multa
    }

    @ModelAttribute("tiposPagamento")
    public TiposPagamento[] getTiposPagamento() {
        return TiposPagamento.values();
    }
}

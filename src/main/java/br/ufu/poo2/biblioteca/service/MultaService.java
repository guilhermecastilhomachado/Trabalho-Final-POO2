package br.ufu.poo2.biblioteca.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.ufu.poo2.biblioteca.model.Multa;
import br.ufu.poo2.biblioteca.repository.MultaRepository;
import br.ufu.poo2.biblioteca.interfaces.OperacaoMultaUsuario;
import br.ufu.poo2.biblioteca.interfaces.AdministracaoMulta;

@Service
public class MultaService implements OperacaoMultaUsuario, AdministracaoMulta {
    private final MultaRepository multaRepository;

    public MultaService(MultaRepository multaRepository) {
        this.multaRepository = multaRepository;
    }

    // Implementação da interface OperacaoMultaUsuario
    @Override
    public boolean pagarMulta(Long multaId) {
        Multa multa = findById(multaId);
        if (multa != null) {
            multa.atualizarEstado();
            multa.calcularValorComJuros();
            boolean sucesso = multa.realizarPagamento();
            if (sucesso) {
                saveMulta(multa);
            }
            return sucesso;
        }
        return false;
    }

    @Override
    public double calcularValorTotal(Long multaId) {
        Multa multa = findById(multaId);
        if (multa != null) {
            multa.atualizarEstado();
            multa.calcularValorComJuros();
            return multa.getValorComJuros();
        }
        return 0.0;
    }

    @Override
    public String getStatusMulta(Long multaId) {
        Multa multa = findById(multaId);
        if (multa != null) {
            multa.atualizarEstado();
            return multa.getEstadoMultaString();
        }
        return "Não encontrada";
    }

    // Implementação da interface AdministracaoMulta
    @Override
    public void absolverMulta(Long multaId, String observacoes) {
        Multa multa = findById(multaId);
        if (multa != null) {
            multa.atualizarEstado();
            multa.absolverMulta(observacoes);
            saveMulta(multa);
        }
    }

    @Override
    public List<Multa> listarMultasPendentes() {
        return multaRepository.findAll().stream()
                .filter(multa -> {
                    multa.atualizarEstado();
                    return "PENDENTE".equals(multa.getEstadoMultaString());
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Multa> listarMultasVencidas() {
        return multaRepository.findAll().stream()
                .filter(multa -> {
                    multa.atualizarEstado();
                    return "VENCIDA".equals(multa.getEstadoMultaString());
                })
                .collect(Collectors.toList());
    }

    @Override
    public void processarMultasVencidas() {
        List<Multa> todasMultas = multaRepository.findAll();
        for (Multa multa : todasMultas) {
            multa.atualizarEstado();
            if (multa.getEstado() != null) {
                multa.getEstado().processar();
                multa.calcularValorComJuros();
                saveMulta(multa);
            }
        }
    }

    // Métodos existentes para compatibilidade
    public void saveMulta(Multa multa) {
        multaRepository.save(multa);
    }

    public List<Multa> listarMultas() {
        return multaRepository.findAll();
    }

    public List<Multa> listaMultasPorUsuario(Long id) {
        return multaRepository.findByUsuarioId(id);
    }

    public Multa findById(Long id) {
        return multaRepository.findById(id).orElse(null);
    }

    public void delete(Multa multa) {
        multaRepository.delete(multa);
    }

    // Método auxiliar para exibir informações detalhadas da multa
    public String getInformacoesDetalhadas(Long multaId) {
        Multa multa = findById(multaId);
        if (multa != null) {
            multa.atualizarEstado();
            multa.calcularValorComJuros();

            StringBuilder info = new StringBuilder();
            info.append("Status: ").append(multa.getEstadoMultaString()).append("\n");
            info.append("Valor original: R$ ").append(String.format("%.2f", multa.getValor())).append("\n");
            info.append("Valor com juros: R$ ").append(String.format("%.2f", multa.getValorComJuros())).append("\n");

            if (multa.isAbsolvidaPorAdmin()) {
                info.append("Multa absolvida pelo administrador\n");
                info.append("Observações: ").append(multa.getObservacoesAdmin());
            }

            return info.toString();
        }
        return "Multa não encontrada";
    }
}

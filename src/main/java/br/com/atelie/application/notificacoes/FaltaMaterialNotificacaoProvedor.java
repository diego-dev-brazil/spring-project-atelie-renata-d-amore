package br.com.atelie.application.notificacoes;

import br.com.atelie.domain.model.ItemFichaTecnica;
import br.com.atelie.domain.model.Material;
import br.com.atelie.domain.model.ModeloBolsa;
import br.com.atelie.domain.model.Notificacao;
import br.com.atelie.domain.repository.MaterialConsultaRepository;
import br.com.atelie.domain.repository.ModeloBolsaConsultaRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Decide QUANDO notificar falta de materiais em estoque e modelos de bolsas
 * cuja produção está bloqueada por falta de insumo. A montagem da notificação
 * fica na {@link NotificacaoFactory} (SRP + OCP + DIP).
 */
@Component
public class FaltaMaterialNotificacaoProvedor implements ProvedorNotificacao {

    private final MaterialConsultaRepository materialConsulta;
    private final ModeloBolsaConsultaRepository modeloConsulta;
    private final NotificacaoFactory notificacaoFactory;

    public FaltaMaterialNotificacaoProvedor(MaterialConsultaRepository materialConsulta,
                                            ModeloBolsaConsultaRepository modeloConsulta,
                                            NotificacaoFactory notificacaoFactory) {
        this.materialConsulta = materialConsulta;
        this.modeloConsulta = modeloConsulta;
        this.notificacaoFactory = notificacaoFactory;
    }

    @Override
    public int ordem() {
        return 1;
    }

    @Override
    public List<Notificacao> gerarNotificacoes() {
        List<Notificacao> lista = new ArrayList<>();

        // 1. Materiais abaixo do estoque mínimo ou esgotados
        for (Material m : materialConsulta.buscarMateriaisComEstoqueBaixo()) {
            lista.add(notificacaoFactory.materialComEstoqueBaixo(m));
        }

        // 2. Modelos de bolsas travados por falta de material na ficha técnica
        for (ModeloBolsa modelo : modeloConsulta.listarTodos()) {
            for (ItemFichaTecnica item : modelo.getFichaTecnica()) {
                Optional<Material> matOpt = materialConsulta.buscarPorId(item.getMaterialId());
                int disponivel = matOpt.map(Material::getQuantidade).orElse(0);
                if (disponivel < item.getQuantidadeNecessaria()) {
                    lista.add(notificacaoFactory.producaoBloqueada(modelo, item, disponivel));
                }
            }
        }

        return lista;
    }
}

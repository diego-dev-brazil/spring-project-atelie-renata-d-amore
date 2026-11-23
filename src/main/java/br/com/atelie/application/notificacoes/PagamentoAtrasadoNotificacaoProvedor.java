package br.com.atelie.application.notificacoes;

import br.com.atelie.domain.model.Aluno;
import br.com.atelie.domain.model.Notificacao;
import br.com.atelie.domain.model.Turma;
import br.com.atelie.domain.repository.AlunoConsultaRepository;
import br.com.atelie.domain.repository.TurmaConsultaRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Decide QUANDO notificar alunas(os) com parcelas de mensalidade atrasadas.
 * A montagem da notificação fica na {@link NotificacaoFactory} (SRP + OCP + DIP).
 */
@Component
public class PagamentoAtrasadoNotificacaoProvedor implements ProvedorNotificacao {

    private final AlunoConsultaRepository alunoConsulta;
    private final TurmaConsultaRepository turmaConsulta;
    private final NotificacaoFactory notificacaoFactory;

    public PagamentoAtrasadoNotificacaoProvedor(AlunoConsultaRepository alunoConsulta,
                                                TurmaConsultaRepository turmaConsulta,
                                                NotificacaoFactory notificacaoFactory) {
        this.alunoConsulta = alunoConsulta;
        this.turmaConsulta = turmaConsulta;
        this.notificacaoFactory = notificacaoFactory;
    }

    @Override
    public int ordem() {
        return 2;
    }

    @Override
    public List<Notificacao> gerarNotificacoes() {
        List<Notificacao> lista = new ArrayList<>();

        for (Aluno aluno : alunoConsulta.buscarInadimplentes()) {
            BigDecimal mensalidade = turmaConsulta.buscarPorId(aluno.getTurmaId())
                    .map(Turma::getValorMensalidade)
                    .orElse(new BigDecimal("280.00"));
            lista.add(notificacaoFactory.pagamentoAtrasado(aluno, mensalidade));
        }

        return lista;
    }
}

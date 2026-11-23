package br.com.atelie.application.notificacoes;

import br.com.atelie.domain.model.Notificacao;
import br.com.atelie.domain.model.Usuario;
import br.com.atelie.domain.repository.UsuarioRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Decide QUANDO notificar aniversários de funcionários do ateliê
 * (aniversariantes do dia e do mês atual). A montagem da notificação fica
 * na {@link NotificacaoFactory} (SRP + OCP + DIP).
 */
@Component
public class AniversarioFuncionarioNotificacaoProvedor implements ProvedorNotificacao {

    private final UsuarioRepository usuarioRepository;
    private final NotificacaoFactory notificacaoFactory;

    public AniversarioFuncionarioNotificacaoProvedor(UsuarioRepository usuarioRepository,
                                                     NotificacaoFactory notificacaoFactory) {
        this.usuarioRepository = usuarioRepository;
        this.notificacaoFactory = notificacaoFactory;
    }

    @Override
    public int ordem() {
        return 3;
    }

    @Override
    public List<Notificacao> gerarNotificacoes() {
        List<Notificacao> lista = new ArrayList<>();
        LocalDate hoje = LocalDate.now();

        for (Usuario u : usuarioRepository.listarTodos()) {
            if (u.getDataNascimento() == null) {
                continue;
            }
            if (u.aniversarioHoje(hoje)) {
                lista.add(notificacaoFactory.aniversarioHoje(u, hoje));
            } else if (u.aniversarioNesteMes(hoje)) {
                lista.add(notificacaoFactory.aniversarioDoMes(u, hoje));
            }
        }

        return lista;
    }
}

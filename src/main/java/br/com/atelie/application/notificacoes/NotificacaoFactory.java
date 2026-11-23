package br.com.atelie.application.notificacoes;

import br.com.atelie.application.formatacao.FormatadorMoeda;
import br.com.atelie.domain.model.Aluno;
import br.com.atelie.domain.model.ItemFichaTecnica;
import br.com.atelie.domain.model.Material;
import br.com.atelie.domain.model.ModeloBolsa;
import br.com.atelie.domain.model.Notificacao;
import br.com.atelie.domain.model.Notificacao.Categoria;
import br.com.atelie.domain.model.Usuario;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Factory (Factory Method) responsável por CRIAR objetos {@link Notificacao}.
 *
 * Antes, cada provedor montava título, mensagem, detalhe, link e urgência na
 * mão e chamava {@code new Notificacao(...)} com 7 parâmetros. Agora os
 * provedores só decidem QUANDO notificar; esta classe decide COMO a
 * notificação é montada.
 *
 * Princípios aplicados:
 * - SRP: provedor = regra de quando avisar; factory = montagem da notificação.
 * - OCP: novo tipo de aviso = novo método aqui, sem mexer nos outros.
 * - DRY: textos, links e categorias ficam em um lugar só.
 */
@Component
public class NotificacaoFactory {

    private static final Locale PT_BR = new Locale("pt", "BR");
    private static final DateTimeFormatter FORMATADOR_DIA_MES =
            DateTimeFormatter.ofPattern("dd 'de' MMMM", PT_BR);
    private static final DateTimeFormatter FORMATADOR_MES =
            DateTimeFormatter.ofPattern("MMMM", PT_BR);

    private final FormatadorMoeda formatadorMoeda;

    public NotificacaoFactory(FormatadorMoeda formatadorMoeda) {
        this.formatadorMoeda = formatadorMoeda;
    }

    // ---------------------------------------------------------------- Estoque

    /** Material zerado ou abaixo do mínimo recomendado. */
    public Notificacao materialComEstoqueBaixo(Material m) {
        boolean esgotado = m.getQuantidade() == 0;
        String titulo = esgotado
                ? "Material Esgotado: " + m.getNome()
                : "Estoque Baixo: " + m.getNome();
        String mensagem = esgotado
                ? "O insumo " + m.getNome() + " (" + m.getCategoria() + ") zerou no estoque."
                : "Restam apenas " + m.getQuantidade() + " " + m.getUnidadeMedida()
                  + " em estoque (mínimo recomendado: " + m.getQuantidadeMinima() + " " + m.getUnidadeMedida() + ").";
        String detalhe = "Categoria: " + m.getCategoria()
                + " • Mínimo: " + m.getQuantidadeMinima() + " " + m.getUnidadeMedida();
        boolean urgente = esgotado || m.getQuantidade() <= Math.max(1, m.getQuantidadeMinima() / 2);

        return new Notificacao(Categoria.FALTA_MATERIAL, titulo, mensagem, detalhe,
                "/estoque", "Repor no Estoque", urgente);
    }

    /** Modelo de bolsa que não pode ser produzido por falta de um material da ficha técnica. */
    public Notificacao producaoBloqueada(ModeloBolsa modelo, ItemFichaTecnica item, int disponivel) {
        String titulo = "Produção Bloqueada: " + modelo.getNome();
        String mensagem = "Falta " + item.getMaterialNome() + " para produzir 1 un. de "
                + modelo.getNome() + " (necessário: " + item.getQuantidadeNecessaria()
                + " " + item.getUnidadeMedida() + ", disponível: " + disponivel + ").";

        return new Notificacao(Categoria.FALTA_MATERIAL, titulo, mensagem,
                "Ficha Técnica • " + modelo.getCategoria(),
                "/modelos", "Ver Ficha Técnica", true);
    }

    // ------------------------------------------------------------- Pagamentos

    /** Aluna(o) com parcelas de mensalidade em atraso. */
    public Notificacao pagamentoAtrasado(Aluno aluno, BigDecimal mensalidade) {
        BigDecimal totalPendente = mensalidade.multiply(BigDecimal.valueOf(aluno.getParcelasPendentes()));
        boolean critico = aluno.getParcelasPendentes() >= 2;

        String titulo = "Pagamento Atrasado: " + aluno.getNome();
        String mensagem = "Possui " + aluno.getParcelasPendentes() + " parcela(s) em atraso na turma \""
                + aluno.getTurmaNome() + "\", totalizando "
                + formatadorMoeda.formatar(totalPendente) + ".";
        String detalhe = "Contato: " + aluno.getTelefone() + " • " + aluno.getEmail();

        return new Notificacao(Categoria.PAGAMENTO_ATRASADO, titulo, mensagem, detalhe,
                "/alunos", "Regularizar Mensalidade", critico);
    }

    // ------------------------------------------------------------ Aniversários

    /** Aniversário de funcionário que acontece hoje (sempre urgente). */
    public Notificacao aniversarioHoje(Usuario u, LocalDate hoje) {
        int idade = hoje.getYear() - u.getDataNascimento().getYear();
        String titulo = "Hoje é aniversário de " + u.getNome() + "!";
        String mensagem = "Nossa(o) " + u.getCargo() + " completa " + idade
                + " anos hoje (" + u.getDataNascimento().format(FORMATADOR_DIA_MES)
                + "). Não esqueça de parabenizar!";
        String detalhe = "Equipe do Ateliê • Perfil: " + u.getPerfil().getDescricao();

        return new Notificacao(Categoria.ANIVERSARIO_FUNCIONARIO, titulo, mensagem, detalhe,
                "/usuarios", "Ver Equipe", true);
    }

    /** Aniversário de funcionário que acontece (ou aconteceu) neste mês. */
    public Notificacao aniversarioDoMes(Usuario u, LocalDate hoje) {
        LocalDate dataNesteAno = u.getDataNascimento().withYear(hoje.getYear());
        boolean jaPassou = dataNesteAno.isBefore(hoje);
        String dia = u.getDataNascimento().format(FORMATADOR_DIA_MES);

        String titulo = "Aniversariante do Mês: " + u.getNome();
        String mensagem = jaPassou
                ? u.getNome() + " (" + u.getCargo() + ") fez aniversário no dia " + dia + "."
                : u.getNome() + " (" + u.getCargo() + ") fará aniversário no dia " + dia + ".";
        String detalhe = "Aniversariantes de " + hoje.format(FORMATADOR_MES);

        return new Notificacao(Categoria.ANIVERSARIO_FUNCIONARIO, titulo, mensagem, detalhe,
                "/usuarios", "Ver Equipe", false);
    }
}

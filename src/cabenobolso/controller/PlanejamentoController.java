package cabenobolso.controller;

import cabenobolso.model.Despesa;
import cabenobolso.model.Participante;
import cabenobolso.model.Planejamento;
import cabenobolso.model.TipoDespesa;
import cabenobolso.model.ValidacaoException;
import cabenobolso.persistence.Persistencia;
import cabenobolso.persistence.PersistenciaException;
import cabenobolso.simulator.ResultadoSimulacao;
import cabenobolso.simulator.SimuladorAlternativas;
import cabenobolso.util.Dinheiro;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador: recebe as entradas em texto vindas da visão, converte, chama o
 * modelo e avisa os ouvintes para atualizar a tela. Não conhece Swing.
 */
public class PlanejamentoController {

    /** Ouvinte notificado sempre que o modelo muda. */
    public interface Ouvinte {
        void planejamentoAlterado();
    }

    private Planejamento planejamento;
    private final Persistencia persistencia;   // depende do contrato, não da implementação
    private final SimuladorAlternativas simulador = new SimuladorAlternativas();
    private final List<Ouvinte> ouvintes = new ArrayList<>();
    private File arquivoAtual;

    public PlanejamentoController(Persistencia persistencia) {
        this.persistencia = persistencia;
        this.planejamento = new Planejamento("Novo planejamento");
    }

    public void adicionarOuvinte(Ouvinte o) {
        ouvintes.add(o);
    }

    private void notificar() {
        for (Ouvinte o : ouvintes) {
            o.planejamentoAlterado();
        }
    }

    public Planejamento getPlanejamento() {
        return planejamento;
    }

    // ------------------------------------------------------------ participantes

    public void cadastrarParticipante(String codigoTxt, String nome, String orcamentoTxt) throws ValidacaoException {
        int codigo = lerCodigo(codigoTxt);
        long orcamento = Dinheiro.paraCentavos(orcamentoTxt);
        planejamento.adicionarParticipante(codigo, nome, orcamento);
        notificar();
    }

    public void alterarParticipante(int codigo, String nome, String orcamentoTxt) throws ValidacaoException {
        long orcamento = Dinheiro.paraCentavos(orcamentoTxt);
        planejamento.alterarParticipante(codigo, nome, orcamento);
        notificar();
    }

    public void excluirParticipante(int codigo) throws ValidacaoException {
        planejamento.removerParticipante(codigo);
        notificar();
    }

    // ------------------------------------------------------------ despesas

    public void incluirDespesa(TipoDespesa tipo, String descricao, String valorTxt, List<Integer> codigos)
            throws ValidacaoException {
        long valor = Dinheiro.paraCentavos(valorTxt);
        planejamento.adicionarDespesa(tipo, descricao, valor, codigos);
        notificar();
    }

    public void editarDespesa(int indice, TipoDespesa tipo, String descricao, String valorTxt, List<Integer> codigos)
            throws ValidacaoException {
        long valor = Dinheiro.paraCentavos(valorTxt);
        planejamento.editarDespesa(indice, tipo, descricao, valor, codigos);
        notificar();
    }

    public void excluirDespesa(int indice) throws ValidacaoException {
        planejamento.removerDespesa(indice);
        notificar();
    }

    public void classificarDespesa(int indice, boolean essencial, String prioridadeTxt) throws ValidacaoException {
        int prioridade = 0;
        if (!essencial) {
            try {
                prioridade = Integer.parseInt(prioridadeTxt.trim());
            } catch (NumberFormatException | NullPointerException e) {
                throw new ValidacaoException("Prioridade deve ser um inteiro positivo.");
            }
        }
        planejamento.buscarDespesa(indice).setClassificacao(essencial, prioridade);
        notificar();
    }

    public ResultadoSimulacao simular() throws ValidacaoException {
        return simulador.simular(planejamento);
    }

    public void marcarParaRevisao(boolean marcado) {
        planejamento.setMarcadoParaRevisao(marcado);
        notificar();
    }

    // ------------------------------------------------------------ arquivos

    public void novoPlanejamento(String nome) {
        planejamento = new Planejamento(nome);
        arquivoAtual = null;
        notificar();
    }

    public void salvar(File arquivo) throws PersistenciaException {
        persistencia.salvar(planejamento, arquivo);
        arquivoAtual = arquivo;
    }

    /** Carrega; em caso de falha, o planejamento em uso é preservado. */
    public void carregar(File arquivo) throws PersistenciaException {
        Planejamento carregado = persistencia.carregar(arquivo);
        planejamento = carregado;
        arquivoAtual = arquivo;
        notificar();
    }

    public File getArquivoAtual() {
        return arquivoAtual;
    }

    // ------------------------------------------------------------ auxiliares

    public String nomeDe(int codigo) {
        try {
            return planejamento.buscarParticipante(codigo).getNome();
        } catch (ValidacaoException e) {
            return "?";
        }
    }

    public List<Participante> getParticipantes() {
        return planejamento.getParticipantes();
    }

    public List<Despesa> getDespesas() {
        return planejamento.getDespesas();
    }

    private int lerCodigo(String txt) throws ValidacaoException {
        if (txt == null || txt.trim().isEmpty()) {
            throw new ValidacaoException("Informe o código do participante.");
        }
        try {
            return Integer.parseInt(txt.trim());
        } catch (NumberFormatException e) {
            throw new ValidacaoException("Código deve ser um número inteiro: " + txt);
        }
    }
}

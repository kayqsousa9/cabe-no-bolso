package cabenobolso.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Raiz do modelo: a atividade planejada, com seus participantes e despesas.
 * Toda alteração é validada antes de mudar o estado (operações atômicas).
 *
 * Coleções:
 *  - TreeMap<Integer, Participante>: busca por código em O(log n), impede código
 *    duplicado e mantém a ordem crescente de códigos (usada no rateio e no resumo).
 *  - ArrayList<Despesa>: mantém a ordem de cadastro e permite editar/excluir por índice.
 */
public class Planejamento implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nome;
    private final Map<Integer, Participante> participantes = new TreeMap<>();
    private final List<Despesa> despesas = new ArrayList<>();
    private boolean marcadoParaRevisao;

    public Planejamento(String nome) {
        this.nome = (nome == null || nome.trim().isEmpty()) ? "Novo planejamento" : nome.trim();
    }

    // ---------------------------------------------------------- participantes

    public Participante adicionarParticipante(int codigo, String nome, long orcamentoCentavos)
            throws ValidacaoException {
        if (participantes.containsKey(codigo)) {
            throw new ValidacaoException("Já existe participante com o código " + codigo + ".");
        }
        Participante p = new Participante(codigo, nome, orcamentoCentavos);
        participantes.put(codigo, p);
        return p;
    }

    public void alterarParticipante(int codigo, String novoNome, long novoOrcamento) throws ValidacaoException {
        buscarParticipante(codigo).alterar(novoNome, novoOrcamento);
    }

    public void removerParticipante(int codigo) throws ValidacaoException {
        Participante p = buscarParticipante(codigo);
        for (Despesa d : despesas) {
            if (d.envolve(p)) {
                throw new ValidacaoException("Não é possível excluir " + p.getNome()
                        + ": há despesas vinculadas (ex.: " + d.getDescricao() + ").");
            }
        }
        participantes.remove(codigo);
    }

    public Participante buscarParticipante(int codigo) throws ValidacaoException {
        Participante p = participantes.get(codigo);
        if (p == null) {
            throw new ValidacaoException("Participante de código " + codigo + " não encontrado.");
        }
        return p;
    }

    public List<Participante> getParticipantes() {
        return Collections.unmodifiableList(new ArrayList<>(participantes.values()));
    }

    // ---------------------------------------------------------- despesas

    public Despesa adicionarDespesa(TipoDespesa tipo, String descricao, long valorCentavos,
                                    List<Integer> codigosParticipantes) throws ValidacaoException {
        Despesa d = montarDespesa(tipo, descricao, valorCentavos, codigosParticipantes);
        despesas.add(d);
        return d;
    }

    public void editarDespesa(int indice, TipoDespesa tipo, String descricao, long valorCentavos,
                              List<Integer> codigosParticipantes) throws ValidacaoException {
        Despesa antiga = buscarDespesa(indice);
        Despesa nova = montarDespesa(tipo, descricao, valorCentavos, codigosParticipantes);
        nova.setClassificacao(antiga.isEssencial(), antiga.getPrioridade());
        despesas.set(indice, nova);
    }

    public void removerDespesa(int indice) throws ValidacaoException {
        buscarDespesa(indice);
        despesas.remove(indice);
    }

    public Despesa buscarDespesa(int indice) throws ValidacaoException {
        if (indice < 0 || indice >= despesas.size()) {
            throw new ValidacaoException("Selecione uma despesa válida.");
        }
        return despesas.get(indice);
    }

    private Despesa montarDespesa(TipoDespesa tipo, String descricao, long valor, List<Integer> codigos)
            throws ValidacaoException {
        if (tipo == null) {
            throw new ValidacaoException("Selecione o tipo da despesa.");
        }
        if (codigos == null || codigos.isEmpty()) {
            throw new ValidacaoException("Selecione pelo menos um participante para a despesa.");
        }
        List<Participante> envolvidos = new ArrayList<>();
        for (int c : codigos) {
            envolvidos.add(buscarParticipante(c));
        }
        return tipo.criar(descricao, valor, envolvidos);
    }

    public List<Despesa> getDespesas() {
        return Collections.unmodifiableList(despesas);
    }

    // ---------------------------------------------------------- resumo

    /** Total individual: soma das contribuições nas despesas em que a pessoa participa. */
    public long totalIndividual(int codigo) {
        long total = 0;
        for (Despesa d : despesas) {   // referência do tipo abstrato -> polimorfismo
            total += d.getContribuicao(codigo);
        }
        return total;
    }

    public long custoTotal() {
        long total = 0;
        for (Despesa d : despesas) {
            total += d.getCustoTotal();
        }
        return total;
    }

    /** Valor excedido do orçamento (0 se dentro do limite). Total igual ao limite está dentro. */
    public long excedente(int codigo) throws ValidacaoException {
        Participante p = buscarParticipante(codigo);
        return Math.max(0, totalIndividual(codigo) - p.getOrcamentoCentavos());
    }

    public boolean algumExcedeOrcamento() {
        for (Participante p : participantes.values()) {
            if (totalIndividual(p.getCodigo()) > p.getOrcamentoCentavos()) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------- outros

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) throws ValidacaoException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValidacaoException("O nome do planejamento não pode ficar vazio.");
        }
        this.nome = nome.trim();
    }

    public boolean isMarcadoParaRevisao() {
        return marcadoParaRevisao;
    }

    public void setMarcadoParaRevisao(boolean marcado) {
        this.marcadoParaRevisao = marcado;
    }
}

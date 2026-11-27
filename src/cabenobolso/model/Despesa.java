package cabenobolso.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Classe abstrata de despesa. Cada subclasse define como o valor informado é
 * rateado entre os participantes envolvidos (polimorfismo em {@link #calcularRateio()}).
 */
public abstract class Despesa implements Serializable {

    private static final long serialVersionUID = 1L;

    private String descricao;
    private long valorCentavos;
    /** Participantes envolvidos, sempre ordenados por código crescente. */
    private final List<Participante> participantes;

    // Dados usados apenas pelo simulador (objetivo extra)
    private boolean essencial = true;
    private int prioridade = 0;

    protected Despesa(String descricao, long valorCentavos, List<Participante> participantes)
            throws ValidacaoException {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new ValidacaoException("A descrição da despesa não pode ficar vazia.");
        }
        if (valorCentavos <= 0) {
            throw new ValidacaoException("O valor da despesa deve ser maior que zero.");
        }
        if (participantes == null || participantes.isEmpty()) {
            throw new ValidacaoException("Selecione pelo menos um participante para a despesa.");
        }
        Set<Participante> semRepeticao = new HashSet<>(participantes);
        if (semRepeticao.size() != participantes.size()) {
            throw new ValidacaoException("Há participantes repetidos na despesa.");
        }
        this.descricao = descricao.trim();
        this.valorCentavos = valorCentavos;
        this.participantes = new ArrayList<>(participantes);
        Collections.sort(this.participantes);
    }

    /**
     * Calcula a contribuição de cada participante envolvido, em centavos.
     * A chave do mapa é o código do participante.
     */
    public abstract Map<Integer, Long> calcularRateio();

    /** Nome do tipo exibido na interface ("Fixa" ou "Por pessoa"). */
    public abstract String getTipo();

    /** Custo total efetivo da despesa (soma das contribuições). */
    public long getCustoTotal() {
        long soma = 0;
        for (long v : calcularRateio().values()) {
            soma += v;
        }
        return soma;
    }

    /** Contribuição de um participante; zero se ele não participa. */
    public long getContribuicao(int codigoParticipante) {
        return calcularRateio().getOrDefault(codigoParticipante, 0L);
    }

    public boolean envolve(Participante p) {
        return participantes.contains(p);
    }

    public String getDescricao() {
        return descricao;
    }

    public long getValorCentavos() {
        return valorCentavos;
    }

    public List<Participante> getParticipantes() {
        return Collections.unmodifiableList(participantes);
    }

    public boolean isEssencial() {
        return essencial;
    }

    public int getPrioridade() {
        return prioridade;
    }

    /** Define classificação para o simulador. Opcionais exigem prioridade inteira positiva. */
    public void setClassificacao(boolean essencial, int prioridade) throws ValidacaoException {
        if (!essencial && prioridade <= 0) {
            throw new ValidacaoException("Despesa opcional exige prioridade inteira positiva.");
        }
        this.essencial = essencial;
        this.prioridade = essencial ? 0 : prioridade;
    }

    @Override
    public String toString() {
        return descricao + " (" + getTipo() + ")";
    }
}

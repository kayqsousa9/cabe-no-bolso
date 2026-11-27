package cabenobolso.simulator;

import cabenobolso.model.Despesa;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Resultado imutável de uma simulação (não altera o planejamento original). */
public class ResultadoSimulacao {

    private final boolean possuiSolucao;
    private final List<Despesa> mantidas;
    private final List<Despesa> retiradas;
    private final Map<Integer, Long> totais;          // por participante
    private final Map<Integer, Long> excessoEssenciais; // quem não cabe só com as essenciais
    private final int somaPrioridades;
    private final long custoTotal;

    ResultadoSimulacao(boolean possuiSolucao, List<Despesa> mantidas, List<Despesa> retiradas,
                       Map<Integer, Long> totais, Map<Integer, Long> excessoEssenciais,
                       int somaPrioridades, long custoTotal) {
        this.possuiSolucao = possuiSolucao;
        this.mantidas = Collections.unmodifiableList(mantidas);
        this.retiradas = Collections.unmodifiableList(retiradas);
        this.totais = Collections.unmodifiableMap(totais);
        this.excessoEssenciais = Collections.unmodifiableMap(excessoEssenciais);
        this.somaPrioridades = somaPrioridades;
        this.custoTotal = custoTotal;
    }

    public boolean isPossuiSolucao() { return possuiSolucao; }
    public List<Despesa> getMantidas() { return mantidas; }
    public List<Despesa> getRetiradas() { return retiradas; }
    public Map<Integer, Long> getTotais() { return totais; }
    public Map<Integer, Long> getExcessoEssenciais() { return excessoEssenciais; }
    public int getSomaPrioridades() { return somaPrioridades; }
    public long getCustoTotal() { return custoTotal; }
}

package cabenobolso.model;

import java.util.List;

/** Tipos de despesa e fábrica para criar a subclasse correta. */
public enum TipoDespesa {
    FIXA("Fixa"),
    POR_PESSOA("Por pessoa");

    private final String rotulo;

    TipoDespesa(String rotulo) {
        this.rotulo = rotulo;
    }

    public Despesa criar(String descricao, long valorCentavos, List<Participante> participantes)
            throws ValidacaoException {
        if (this == FIXA) {
            return new DespesaFixa(descricao, valorCentavos, participantes);
        }
        return new DespesaPorPessoa(descricao, valorCentavos, participantes);
    }

    public static TipoDespesa de(Despesa d) {
        return d instanceof DespesaFixa ? FIXA : POR_PESSOA;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}

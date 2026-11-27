package cabenobolso.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Despesa cobrada por pessoa: cada selecionado paga o valor unitário informado. */
public class DespesaPorPessoa extends Despesa {

    private static final long serialVersionUID = 1L;

    public DespesaPorPessoa(String descricao, long valorUnitarioCentavos, List<Participante> participantes)
            throws ValidacaoException {
        super(descricao, valorUnitarioCentavos, participantes);
    }

    @Override
    public Map<Integer, Long> calcularRateio() {
        Map<Integer, Long> rateio = new LinkedHashMap<>();
        for (Participante p : getParticipantes()) {
            rateio.put(p.getCodigo(), getValorCentavos());
        }
        return rateio;
    }

    @Override
    public String getTipo() {
        return "Por pessoa";
    }
}

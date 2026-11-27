package cabenobolso.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Despesa de valor fixo dividido entre os selecionados. Os centavos restantes
 * da divisão são distribuídos, um a um, pela ordem crescente dos códigos.
 */
public class DespesaFixa extends Despesa {

    private static final long serialVersionUID = 1L;

    public DespesaFixa(String descricao, long valorCentavos, List<Participante> participantes)
            throws ValidacaoException {
        super(descricao, valorCentavos, participantes);
    }

    @Override
    public Map<Integer, Long> calcularRateio() {
        List<Participante> lista = getParticipantes(); // já ordenada por código
        int n = lista.size();
        long base = getValorCentavos() / n;
        long resto = getValorCentavos() % n;
        Map<Integer, Long> rateio = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            rateio.put(lista.get(i).getCodigo(), base + (i < resto ? 1 : 0));
        }
        return rateio;
    }

    @Override
    public String getTipo() {
        return "Fixa";
    }
}

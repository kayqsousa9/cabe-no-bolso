package cabenobolso.simulator;

import cabenobolso.model.Despesa;
import cabenobolso.model.Participante;
import cabenobolso.model.Planejamento;
import cabenobolso.model.ValidacaoException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Objetivo extra. Mantém todas as despesas essenciais e escolhe o subconjunto
 * de opcionais com MAIOR soma de prioridades que respeite o orçamento de cada
 * participante.
 *
 * Algoritmo: busca exaustiva (força bruta) por máscara de bits. Com até 10
 * opcionais existem no máximo 2^10 = 1024 combinações, e cada uma é verificada
 * em O(despesas x participantes) — instantâneo e com garantia de ótimo.
 * Empates: fica a primeira combinação ótima encontrada (qualquer empate é aceito).
 */
public class SimuladorAlternativas {

    public static final int MAX_OPCIONAIS = 10;

    public ResultadoSimulacao simular(Planejamento plano) throws ValidacaoException {
        List<Participante> pessoas = plano.getParticipantes();
        List<Despesa> essenciais = new ArrayList<>();
        List<Despesa> opcionais = new ArrayList<>();
        for (Despesa d : plano.getDespesas()) {
            if (d.isEssencial()) {
                essenciais.add(d);
            } else {
                opcionais.add(d);
            }
        }
        if (opcionais.size() > MAX_OPCIONAIS) {
            throw new ValidacaoException("O simulador aceita até " + MAX_OPCIONAIS + " despesas opcionais.");
        }

        // 1) Custo das essenciais por pessoa
        Map<Integer, Long> base = new LinkedHashMap<>();
        for (Participante p : pessoas) {
            long t = 0;
            for (Despesa d : essenciais) {
                t += d.getContribuicao(p.getCodigo());
            }
            base.put(p.getCodigo(), t);
        }

        Map<Integer, Long> excesso = new LinkedHashMap<>();
        for (Participante p : pessoas) {
            long e = base.get(p.getCodigo()) - p.getOrcamentoCentavos();
            if (e > 0) {
                excesso.put(p.getCodigo(), e);
            }
        }
        if (!excesso.isEmpty()) {
            return new ResultadoSimulacao(false, essenciais, opcionais, base, excesso, 0, soma(base));
        }

        // 2) Testa todas as combinações de opcionais
        int n = opcionais.size();
        int melhorMascara = 0;
        int melhorPrioridade = -1;
        for (int mascara = 0; mascara < (1 << n); mascara++) {
            int prioridade = 0;
            for (int i = 0; i < n; i++) {
                if ((mascara & (1 << i)) != 0) {
                    prioridade += opcionais.get(i).getPrioridade();
                }
            }
            if (prioridade <= melhorPrioridade) {
                continue; // não pode melhorar
            }
            if (cabeNoOrcamento(pessoas, base, opcionais, mascara)) {
                melhorPrioridade = prioridade;
                melhorMascara = mascara;
            }
        }

        // 3) Monta o resultado
        List<Despesa> mantidas = new ArrayList<>(essenciais);
        List<Despesa> retiradas = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if ((melhorMascara & (1 << i)) != 0) {
                mantidas.add(opcionais.get(i));
            } else {
                retiradas.add(opcionais.get(i));
            }
        }
        // mantém a ordem original do planejamento
        List<Despesa> ordem = plano.getDespesas();
        mantidas.sort((a, b) -> Integer.compare(ordem.indexOf(a), ordem.indexOf(b)));

        Map<Integer, Long> totais = new LinkedHashMap<>();
        for (Participante p : pessoas) {
            long t = 0;
            for (Despesa d : mantidas) {
                t += d.getContribuicao(p.getCodigo());
            }
            totais.put(p.getCodigo(), t);
        }
        return new ResultadoSimulacao(true, mantidas, retiradas, totais, excesso,
                melhorPrioridade, soma(totais));
    }

    private boolean cabeNoOrcamento(List<Participante> pessoas, Map<Integer, Long> base,
                                    List<Despesa> opcionais, int mascara) {
        for (Participante p : pessoas) {
            long t = base.get(p.getCodigo());
            for (int i = 0; i < opcionais.size(); i++) {
                if ((mascara & (1 << i)) != 0) {
                    t += opcionais.get(i).getContribuicao(p.getCodigo());
                }
            }
            if (t > p.getOrcamentoCentavos()) {
                return false;
            }
        }
        return true;
    }

    private long soma(Map<Integer, Long> m) {
        long s = 0;
        for (long v : m.values()) {
            s += v;
        }
        return s;
    }
}

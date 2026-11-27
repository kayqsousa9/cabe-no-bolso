package cabenobolso.model;

import java.io.Serializable;

/** Participante do planejamento, identificado por um código único. */
public class Participante implements Serializable, Comparable<Participante> {

    private static final long serialVersionUID = 1L;

    private final int codigo;
    private String nome;
    private long orcamentoCentavos;

    public Participante(int codigo, String nome, long orcamentoCentavos) throws ValidacaoException {
        if (codigo <= 0) {
            throw new ValidacaoException("O código deve ser um inteiro positivo.");
        }
        validarNome(nome);
        validarOrcamento(orcamentoCentavos);
        this.codigo = codigo;
        this.nome = nome.trim();
        this.orcamentoCentavos = orcamentoCentavos;
    }

    static void validarNome(String nome) throws ValidacaoException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValidacaoException("O nome do participante não pode ficar vazio.");
        }
    }

    static void validarOrcamento(long orcamento) throws ValidacaoException {
        if (orcamento < 0) {
            throw new ValidacaoException("O orçamento deve ser maior ou igual a zero.");
        }
    }

    public int getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public long getOrcamentoCentavos() {
        return orcamentoCentavos;
    }

    /** Alteração com validação: em caso de erro o estado anterior é mantido. */
    void alterar(String novoNome, long novoOrcamento) throws ValidacaoException {
        validarNome(novoNome);
        validarOrcamento(novoOrcamento);
        this.nome = novoNome.trim();
        this.orcamentoCentavos = novoOrcamento;
    }

    @Override
    public int compareTo(Participante outro) {
        return Integer.compare(codigo, outro.codigo);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Participante && ((Participante) o).codigo == codigo;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nome;
    }
}

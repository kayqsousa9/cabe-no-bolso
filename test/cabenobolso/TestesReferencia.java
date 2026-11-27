package cabenobolso;

import cabenobolso.model.Despesa;
import cabenobolso.model.Planejamento;
import cabenobolso.model.TipoDespesa;
import cabenobolso.model.ValidacaoException;
import cabenobolso.persistence.ArquivoPersistencia;
import cabenobolso.persistence.Persistencia;
import cabenobolso.persistence.PersistenciaException;
import cabenobolso.simulator.ResultadoSimulacao;
import cabenobolso.simulator.SimuladorAlternativas;
import cabenobolso.util.Dinheiro;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Testes automatizados dos casos obrigatórios (seção 4) e do simulador (seção 7).
 * Sem dependências externas: execute com  java -cp out cabenobolso.TestesReferencia
 */
public class TestesReferencia {

    private static int aprovados = 0;
    private static int reprovados = 0;

    public static void main(String[] args) throws Exception {
        testeCasoPrincipal();
        testeCentavos();
        testeEntradasInvalidas();
        testeAlteracaoOrcamento();
        testeExclusaoDespesa();
        testeExclusaoParticipanteVinculado();
        testeSalvarReiniciar();
        testeArquivoProblematico();
        testeSimulador();
        testeSimuladorSemSolucao();

        System.out.println();
        System.out.println("Resultado: " + aprovados + " aprovados, " + reprovados + " reprovados.");
        if (reprovados > 0) {
            System.exit(1);
        }
    }

    // --------------------------------------------------------------- cenários

    /** Monta o caso de referência da seção 4. */
    public static Planejamento casoPrincipal() throws ValidacaoException {
        Planejamento p = new Planejamento("Passeio da turma");
        p.adicionarParticipante(1, "Ana", 7000);
        p.adicionarParticipante(2, "Bruno", 6000);
        p.adicionarParticipante(3, "Carla", 7000);
        p.adicionarDespesa(TipoDespesa.FIXA, "Transporte", 9000, Arrays.asList(1, 2, 3));
        p.adicionarDespesa(TipoDespesa.POR_PESSOA, "Almoço", 2000, Arrays.asList(1, 2, 3));
        p.adicionarDespesa(TipoDespesa.FIXA, "Atividade recreativa", 3000, Arrays.asList(1, 3));
        p.adicionarDespesa(TipoDespesa.POR_PESSOA, "Sobremesa", 1000, Arrays.asList(1, 2, 3));
        return p;
    }

    static void testeCasoPrincipal() throws Exception {
        titulo("Caso principal (seção 4)");
        Planejamento p = casoPrincipal();
        long[][] esperado = {
                {3000, 2000, 1500, 1000, 7500},
                {3000, 2000, 0, 1000, 6000},
                {3000, 2000, 1500, 1000, 7500}};
        List<Despesa> ds = p.getDespesas();
        for (int cod = 1; cod <= 3; cod++) {
            for (int j = 0; j < 4; j++) {
                verificar(p.buscarParticipante(cod).getNome() + " / " + ds.get(j).getDescricao(),
                        esperado[cod - 1][j], ds.get(j).getContribuicao(cod));
            }
            verificar(p.buscarParticipante(cod).getNome() + " total", esperado[cod - 1][4], p.totalIndividual(cod));
        }
        verificar("Custo total", 21000, p.custoTotal());
        verificar("Ana excede", 500, p.excedente(1));
        verificar("Bruno excede (igual ao limite = dentro)", 0, p.excedente(2));
        verificar("Carla excede", 500, p.excedente(3));
    }

    static void testeCentavos() throws Exception {
        titulo("Centavos no rateio");
        Planejamento p = new Planejamento("Centavos");
        p.adicionarParticipante(3, "Carla", 0);
        p.adicionarParticipante(1, "Ana", 0);
        p.adicionarParticipante(2, "Bruno", 0);
        Despesa d = p.adicionarDespesa(TipoDespesa.FIXA, "Teste", 10000, Arrays.asList(3, 1, 2));
        verificar("Código 1", 3334, d.getContribuicao(1));
        verificar("Código 2", 3333, d.getContribuicao(2));
        verificar("Código 3", 3333, d.getContribuicao(3));
        verificar("Soma", 10000, d.getCustoTotal());
    }

    static void testeEntradasInvalidas() throws Exception {
        titulo("Entrada ou vínculo inválido");
        Planejamento p = casoPrincipal();
        int antes = p.getDespesas().size();
        long totalAntes = p.custoTotal();
        espera("Despesa sem participantes", () ->
                p.adicionarDespesa(TipoDespesa.FIXA, "X", 1000, Arrays.asList()));
        espera("Valor negativo", () ->
                p.adicionarDespesa(TipoDespesa.FIXA, "X", -500, Arrays.asList(1)));
        espera("Valor zero", () ->
                p.adicionarDespesa(TipoDespesa.FIXA, "X", 0, Arrays.asList(1)));
        espera("Descrição vazia", () ->
                p.adicionarDespesa(TipoDespesa.FIXA, "  ", 1000, Arrays.asList(1)));
        espera("Participante repetido", () ->
                p.adicionarDespesa(TipoDespesa.FIXA, "X", 1000, Arrays.asList(1, 1)));
        espera("Participante inexistente", () ->
                p.adicionarDespesa(TipoDespesa.FIXA, "X", 1000, Arrays.asList(9)));
        espera("Código duplicado", () -> p.adicionarParticipante(1, "Outra", 100));
        espera("Nome vazio", () -> p.adicionarParticipante(7, "", 100));
        espera("Orçamento negativo", () -> p.adicionarParticipante(7, "Davi", -1));
        espera("Valor em texto inválido", () -> Dinheiro.paraCentavos("abc"));
        espera("Campo de valor vazio", () -> Dinheiro.paraCentavos(""));
        espera("Editar com valor negativo", () ->
                p.editarDespesa(0, TipoDespesa.FIXA, "Transporte", -1, Arrays.asList(1, 2, 3)));
        verificar("Quantidade de despesas inalterada", antes, p.getDespesas().size());
        verificar("Custo total inalterado", totalAntes, p.custoTotal());
        verificar("Orçamento de Ana inalterado", 7000, p.buscarParticipante(1).getOrcamentoCentavos());
    }

    static void testeAlteracaoOrcamento() throws Exception {
        titulo("Alteração de orçamento");
        Planejamento p = casoPrincipal();
        p.alterarParticipante(1, "Ana", 8000);
        verificar("Custo de Ana mantido", 7500, p.totalIndividual(1));
        verificar("Ana agora dentro do limite", 0, p.excedente(1));
    }

    static void testeExclusaoDespesa() throws Exception {
        titulo("Exclusão de despesa");
        Planejamento p = casoPrincipal();
        p.removerDespesa(2); // atividade recreativa
        for (int c = 1; c <= 3; c++) {
            verificar("Total do código " + c, 6000, p.totalIndividual(c));
        }
        verificar("Custo total", 18000, p.custoTotal());
    }

    static void testeExclusaoParticipanteVinculado() throws Exception {
        titulo("Exclusão de participante com vínculo");
        Planejamento p = casoPrincipal();
        espera("Excluir Bruno com despesas vinculadas", () -> p.removerParticipante(2));
        verificar("Participantes inalterados", 3, p.getParticipantes().size());
        p.adicionarParticipante(4, "Davi", 1000);
        p.removerParticipante(4);
        verificar("Participante sem vínculo excluído", 3, p.getParticipantes().size());
    }

    static void testeSalvarReiniciar() throws Exception {
        titulo("Salvar e reiniciar");
        Persistencia persistencia = new ArquivoPersistencia();
        File f = File.createTempFile("cnb-teste", ".cnb");
        f.deleteOnExit();
        Planejamento original = casoPrincipal();
        persistencia.salvar(original, f);
        persistencia.salvar(original, f); // salvar duas vezes não duplica
        Planejamento rec = persistencia.carregar(f);
        verificar("Participantes recuperados", 3, rec.getParticipantes().size());
        verificar("Despesas recuperadas", 4, rec.getDespesas().size());
        verificar("Custo total recuperado", 21000, rec.custoTotal());
        verificar("Total de Bruno recuperado", 6000, rec.totalIndividual(2));
        // Vínculo é a MESMA instância de participante (sem duplicar objetos)
        boolean mesmaInstancia = rec.getDespesas().get(0).getParticipantes().get(0) == rec.buscarParticipante(1);
        verificar("Vínculo despesa-participante preservado", 1, mesmaInstancia ? 1 : 0);
        rec.alterarParticipante(1, "Ana Maria", 7000);
        verificar("Alteração reflete na despesa", 1,
                rec.getDespesas().get(0).getParticipantes().get(0).getNome().equals("Ana Maria") ? 1 : 0);
    }

    static void testeArquivoProblematico() throws Exception {
        titulo("Problema no arquivo");
        Persistencia persistencia = new ArquivoPersistencia();
        esperaArquivo("Arquivo ausente", () -> persistencia.carregar(new File("nao-existe-123.cnb")));
        File invalido = File.createTempFile("cnb-invalido", ".cnb");
        invalido.deleteOnExit();
        try (FileWriter w = new FileWriter(invalido)) {
            w.write("isto nao e um planejamento");
        } catch (IOException e) {
            throw e;
        }
        esperaArquivo("Arquivo inválido", () -> persistencia.carregar(invalido));

        // Pelo controlador: falha ao carregar preserva o planejamento em uso
        cabenobolso.controller.PlanejamentoController c =
                new cabenobolso.controller.PlanejamentoController(persistencia);
        verificar("Inicia com planejamento vazio", 0, c.getParticipantes().size());
        c.cadastrarParticipante("1", "Ana", "70,00");
        try {
            c.carregar(invalido);
        } catch (PersistenciaException esperado) {
            // ok
        }
        verificar("Planejamento em uso preservado após falha", 1, c.getParticipantes().size());
    }

    static void testeSimulador() throws Exception {
        titulo("Simulador (seção 7)");
        Planejamento p = casoPrincipal();
        p.buscarDespesa(2).setClassificacao(false, 3); // atividade recreativa
        p.buscarDespesa(3).setClassificacao(false, 1); // sobremesa
        ResultadoSimulacao r = new SimuladorAlternativas().simular(p);
        verificar("Possui solução", 1, r.isPossuiSolucao() ? 1 : 0);
        verificar("Retira só a sobremesa", 1,
                r.getRetiradas().size() == 1 && r.getRetiradas().get(0).getDescricao().equals("Sobremesa") ? 1 : 0);
        verificar("Ana", 6500, r.getTotais().get(1));
        verificar("Bruno", 5000, r.getTotais().get(2));
        verificar("Carla", 6500, r.getTotais().get(3));
        verificar("Total", 18000, r.getCustoTotal());
        verificar("Original preservado", 21000, p.custoTotal());
    }

    static void testeSimuladorSemSolucao() throws Exception {
        titulo("Simulador sem solução");
        Planejamento p = casoPrincipal();
        p.buscarDespesa(2).setClassificacao(false, 3);
        p.buscarDespesa(3).setClassificacao(false, 1);
        p.alterarParticipante(1, "Ana", 4000);
        ResultadoSimulacao r = new SimuladorAlternativas().simular(p);
        verificar("Sem solução", 0, r.isPossuiSolucao() ? 1 : 0);
        verificar("Essenciais de Ana excedem R$ 10,00", 1000, r.getExcessoEssenciais().get(1));
    }

    // --------------------------------------------------------------- auxiliares

    interface Acao {
        void run() throws Exception;
    }

    private static void titulo(String t) {
        System.out.println("\n== " + t + " ==");
    }

    private static void verificar(String nome, long esperado, long obtido) {
        boolean ok = esperado == obtido;
        registrar(ok, String.format("%-45s esperado=%-8d obtido=%-8d", nome, esperado, obtido));
    }

    private static void espera(String nome, Acao a) {
        try {
            a.run();
            registrar(false, nome + " -> deveria ter sido recusado");
        } catch (ValidacaoException e) {
            registrar(true, String.format("%-45s recusado: %s", nome, e.getMessage()));
        } catch (Exception e) {
            registrar(false, nome + " -> exceção inesperada " + e);
        }
    }

    private static void esperaArquivo(String nome, Acao a) {
        try {
            a.run();
            registrar(false, nome + " -> deveria falhar");
        } catch (PersistenciaException e) {
            registrar(true, String.format("%-45s mensagem: %s", nome, e.getMessage()));
        } catch (Exception e) {
            registrar(false, nome + " -> exceção inesperada " + e);
        }
    }

    private static void registrar(boolean ok, String msg) {
        if (ok) {
            aprovados++;
        } else {
            reprovados++;
        }
        System.out.println((ok ? "[OK]    " : "[FALHA] ") + msg);
    }
}

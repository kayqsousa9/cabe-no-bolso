package cabenobolso.view;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Despesa;
import cabenobolso.model.Participante;
import cabenobolso.model.ValidacaoException;
import cabenobolso.simulator.ResultadoSimulacao;
import cabenobolso.util.Dinheiro;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Map;

/** Aba do objetivo extra: simula alternativas sem alterar o planejamento. */
public class SimuladorPanel extends JPanel {

    private final PlanejamentoController controller;
    private final JTextArea saida = new JTextArea(18, 60);

    public SimuladorPanel(PlanejamentoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Classifique as despesas na aba Despesas e clique em:"));
        JButton btn = new JButton("Simular alternativas");
        topo.add(btn);
        add(topo, BorderLayout.NORTH);

        saida.setEditable(false);
        saida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        add(new JScrollPane(saida), BorderLayout.CENTER);

        btn.addActionListener(e -> simular());
    }

    private void simular() {
        try {
            ResultadoSimulacao r = controller.simular();
            StringBuilder sb = new StringBuilder();
            if (!r.isPossuiSolucao()) {
                sb.append("SEM SOLUÇÃO: as despesas essenciais não cabem no orçamento.\n\n");
                for (Map.Entry<Integer, Long> e : r.getExcessoEssenciais().entrySet()) {
                    sb.append(String.format("  %-12s essenciais excedem em %s%n",
                            controller.nomeDe(e.getKey()), Dinheiro.formatar(e.getValue())));
                }
            } else {
                sb.append("Melhor alternativa (soma de prioridades = ").append(r.getSomaPrioridades()).append(")\n\n");
                sb.append("Mantidas:\n");
                for (Despesa d : r.getMantidas()) {
                    sb.append("  + ").append(d).append(d.isEssencial() ? " [essencial]" : " [opcional]").append('\n');
                }
                sb.append("Retiradas:\n");
                if (r.getRetiradas().isEmpty()) {
                    sb.append("  (nenhuma)\n");
                }
                for (Despesa d : r.getRetiradas()) {
                    sb.append("  - ").append(d).append('\n');
                }
                sb.append(String.format("%n%-12s %12s %12s %12s%n", "Pessoa", "Antes", "Depois", "Orçamento"));
                for (Participante p : controller.getParticipantes()) {
                    sb.append(String.format("%-12s %12s %12s %12s%n", p.getNome(),
                            Dinheiro.formatarSemSimbolo(controller.getPlanejamento().totalIndividual(p.getCodigo())),
                            Dinheiro.formatarSemSimbolo(r.getTotais().get(p.getCodigo())),
                            Dinheiro.formatarSemSimbolo(p.getOrcamentoCentavos())));
                }
                sb.append(String.format("%-12s %12s %12s%n", "TOTAL",
                        Dinheiro.formatarSemSimbolo(controller.getPlanejamento().custoTotal()),
                        Dinheiro.formatarSemSimbolo(r.getCustoTotal())));
            }
            sb.append("\n(O planejamento original não foi alterado.)");
            saida.setText(sb.toString());
        } catch (ValidacaoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Simulador", JOptionPane.WARNING_MESSAGE);
        }
    }
}

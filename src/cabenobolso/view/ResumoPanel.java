package cabenobolso.view;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Despesa;
import cabenobolso.model.Participante;
import cabenobolso.model.Planejamento;
import cabenobolso.util.Dinheiro;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * Aba de resumo: matriz participante x despesa, total individual, orçamento e
 * situação (dentro do limite ou valor excedido) e custo total.
 */
public class ResumoPanel extends JPanel implements PlanejamentoController.Ouvinte {

    private final PlanejamentoController controller;
    private final DefaultTableModel modelo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JLabel lblTotal = new JLabel();
    private final JLabel lblAviso = new JLabel();
    private final JCheckBox chkRevisao = new JCheckBox("Marcar planejamento para revisão");

    public ResumoPanel(PlanejamentoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTable tabela = new JTable(modelo);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new GridLayout(3, 1, 4, 4));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 15f));
        rodape.add(lblTotal);
        rodape.add(lblAviso);
        rodape.add(chkRevisao);
        add(rodape, BorderLayout.SOUTH);

        chkRevisao.addActionListener(e -> controller.marcarParaRevisao(chkRevisao.isSelected()));

        controller.adicionarOuvinte(this);
        planejamentoAlterado();
    }

    @Override
    public void planejamentoAlterado() {
        Planejamento plano = controller.getPlanejamento();
        java.util.List<Despesa> despesas = plano.getDespesas();

        java.util.List<String> colunas = new java.util.ArrayList<>();
        colunas.add("Pessoa");
        for (Despesa d : despesas) {
            colunas.add(d.getDescricao());
        }
        colunas.add("Total");
        colunas.add("Orçamento");
        colunas.add("Situação");
        modelo.setColumnIdentifiers(colunas.toArray());
        modelo.setRowCount(0);

        for (Participante p : plano.getParticipantes()) {
            java.util.List<Object> linha = new java.util.ArrayList<>();
            linha.add(p.getNome());
            for (Despesa d : despesas) {
                linha.add(Dinheiro.formatarSemSimbolo(d.getContribuicao(p.getCodigo())));
            }
            long total = plano.totalIndividual(p.getCodigo());
            long excesso = total - p.getOrcamentoCentavos();
            linha.add(Dinheiro.formatarSemSimbolo(total));
            linha.add(Dinheiro.formatarSemSimbolo(p.getOrcamentoCentavos()));
            linha.add(excesso > 0 ? "Excede em " + Dinheiro.formatar(excesso)
                    : (excesso == 0 ? "Dentro (igual ao limite)" : "Dentro do orçamento"));
            modelo.addRow(linha.toArray());
        }

        lblTotal.setText("Custo total: " + Dinheiro.formatar(plano.custoTotal())
                + "   |   Planejamento: " + plano.getNome());
        lblAviso.setText(plano.algumExcedeOrcamento()
                ? "<html><font color='#B00020'>Atenção: há participantes acima do orçamento. "
                + "Você pode salvar e marcar o planejamento para revisão.</font></html>"
                : "<html><font color='#1B5E20'>Todos os participantes estão dentro do orçamento.</font></html>");
        chkRevisao.setSelected(plano.isMarcadoParaRevisao());
    }
}

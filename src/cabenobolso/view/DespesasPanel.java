package cabenobolso.view;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Despesa;
import cabenobolso.model.Participante;
import cabenobolso.model.TipoDespesa;
import cabenobolso.model.ValidacaoException;
import cabenobolso.util.Dinheiro;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

/** Aba de inclusão, edição e exclusão de despesas. */
public class DespesasPanel extends JPanel implements PlanejamentoController.Ouvinte {

    private final PlanejamentoController controller;
    private final JTextField txtDescricao = new JTextField(18);
    private final JTextField txtValor = new JTextField(8);
    private final JComboBox<TipoDespesa> cbTipo = new JComboBox<>(TipoDespesa.values());
    private final JPanel painelParticipantes = new JPanel();
    private final Map<Integer, JCheckBox> checks = new LinkedHashMap<>();
    private final JCheckBox chkEssencial = new JCheckBox("Essencial", true);
    private final JTextField txtPrioridade = new JTextField(4);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"#", "Descrição", "Tipo", "Valor informado", "Custo total", "Participantes", "Simulador"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public DespesasPanel(PlanejamentoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Dados da despesa"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Descrição:"), g);
        g.gridx = 1; form.add(txtDescricao, g);
        g.gridx = 2; form.add(new JLabel("Tipo:"), g);
        g.gridx = 3; form.add(cbTipo, g);
        g.gridx = 4; form.add(new JLabel("Valor (R$):"), g);
        g.gridx = 5; form.add(txtValor, g);

        painelParticipantes.setLayout(new BoxLayout(painelParticipantes, BoxLayout.Y_AXIS));
        JScrollPane spPart = new JScrollPane(painelParticipantes);
        spPart.setPreferredSize(new Dimension(200, 90));
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Participantes:"), g);
        g.gridx = 1; g.gridwidth = 2; form.add(spPart, g);

        JPanel simul = new JPanel(new FlowLayout(FlowLayout.LEFT));
        simul.setBorder(BorderFactory.createTitledBorder("Simulador (opcional)"));
        simul.add(chkEssencial);
        simul.add(new JLabel("Prioridade:"));
        simul.add(txtPrioridade);
        JButton btnClassificar = new JButton("Aplicar à selecionada");
        simul.add(btnClassificar);
        g.gridx = 3; g.gridwidth = 3; form.add(simul, g);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnIncluir = new JButton("Incluir");
        JButton btnEditar = new JButton("Salvar edição da selecionada");
        JButton btnExcluir = new JButton("Excluir selecionada");
        JButton btnLimpar = new JButton("Limpar");
        botoes.add(btnIncluir);
        botoes.add(btnEditar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 6; form.add(botoes, g);

        add(form, BorderLayout.NORTH);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        chkEssencial.addActionListener(e -> txtPrioridade.setEnabled(!chkEssencial.isSelected()));
        txtPrioridade.setEnabled(false);

        btnIncluir.addActionListener(e -> executar(() -> controller.incluirDespesa(
                (TipoDespesa) cbTipo.getSelectedItem(), txtDescricao.getText(), txtValor.getText(), selecionados())));
        btnEditar.addActionListener(e -> executar(() -> controller.editarDespesa(indiceSelecionado(),
                (TipoDespesa) cbTipo.getSelectedItem(), txtDescricao.getText(), txtValor.getText(), selecionados())));
        btnExcluir.addActionListener(e -> executar(() -> {
            int i = indiceSelecionado();
            int ok = JOptionPane.showConfirmDialog(this, "Excluir a despesa selecionada?", "Confirmar",
                    JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                controller.excluirDespesa(i);
            }
        }));
        btnClassificar.addActionListener(e -> executar(() -> controller.classificarDespesa(
                indiceSelecionado(), chkEssencial.isSelected(), txtPrioridade.getText())));
        btnLimpar.addActionListener(e -> limpar());

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherComSelecionada();
            }
        });

        controller.adicionarOuvinte(this);
        planejamentoAlterado();
    }

    private List<Integer> selecionados() {
        List<Integer> codigos = new ArrayList<>();
        for (Map.Entry<Integer, JCheckBox> e : checks.entrySet()) {
            if (e.getValue().isSelected()) {
                codigos.add(e.getKey());
            }
        }
        return codigos;
    }

    private int indiceSelecionado() throws ValidacaoException {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            throw new ValidacaoException("Selecione uma despesa na tabela.");
        }
        return linha;
    }

    private void preencherComSelecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0 || linha >= controller.getDespesas().size()) {
            return;
        }
        Despesa d = controller.getDespesas().get(linha);
        txtDescricao.setText(d.getDescricao());
        txtValor.setText(Dinheiro.formatarSemSimbolo(d.getValorCentavos()));
        cbTipo.setSelectedItem(TipoDespesa.de(d));
        for (Map.Entry<Integer, JCheckBox> e : checks.entrySet()) {
            boolean marcado = false;
            for (Participante p : d.getParticipantes()) {
                if (p.getCodigo() == e.getKey()) {
                    marcado = true;
                }
            }
            e.getValue().setSelected(marcado);
        }
        chkEssencial.setSelected(d.isEssencial());
        txtPrioridade.setEnabled(!d.isEssencial());
        txtPrioridade.setText(d.isEssencial() ? "" : String.valueOf(d.getPrioridade()));
    }

    private void executar(ParticipantesPanel.Acao acao) {
        try {
            acao.run();
        } catch (ValidacaoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpar() {
        txtDescricao.setText("");
        txtValor.setText("");
        cbTipo.setSelectedIndex(0);
        for (JCheckBox c : checks.values()) {
            c.setSelected(false);
        }
        chkEssencial.setSelected(true);
        txtPrioridade.setText("");
        txtPrioridade.setEnabled(false);
        tabela.clearSelection();
    }

    @Override
    public void planejamentoAlterado() {
        // checkboxes de participantes
        painelParticipantes.removeAll();
        checks.clear();
        for (Participante p : controller.getParticipantes()) {
            JCheckBox c = new JCheckBox(p.toString());
            checks.put(p.getCodigo(), c);
            painelParticipantes.add(c);
        }
        painelParticipantes.revalidate();
        painelParticipantes.repaint();

        // tabela
        int sel = tabela.getSelectedRow();
        modelo.setRowCount(0);
        int i = 1;
        for (Despesa d : controller.getDespesas()) {
            StringJoiner nomes = new StringJoiner(", ");
            for (Participante p : d.getParticipantes()) {
                nomes.add(p.getNome());
            }
            String sim = d.isEssencial() ? "Essencial" : "Opcional (prior. " + d.getPrioridade() + ")";
            modelo.addRow(new Object[]{i++, d.getDescricao(), d.getTipo(),
                    Dinheiro.formatar(d.getValorCentavos()), Dinheiro.formatar(d.getCustoTotal()),
                    nomes.toString(), sim});
        }
        if (sel >= 0 && sel < modelo.getRowCount()) {
            tabela.setRowSelectionInterval(sel, sel);
        } else {
            limpar();
        }
    }
}

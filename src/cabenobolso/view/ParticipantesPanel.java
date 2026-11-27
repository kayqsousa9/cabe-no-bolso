package cabenobolso.view;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Participante;
import cabenobolso.model.ValidacaoException;
import cabenobolso.util.Dinheiro;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Aba de cadastro, alteração e exclusão de participantes. */
public class ParticipantesPanel extends JPanel implements PlanejamentoController.Ouvinte {

    private final PlanejamentoController controller;
    private final JTextField txtCodigo = new JTextField(6);
    private final JTextField txtNome = new JTextField(18);
    private final JTextField txtOrcamento = new JTextField(10);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Código", "Nome", "Orçamento"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public ParticipantesPanel(PlanejamentoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Dados do participante"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Código:"), g);
        g.gridx = 1; form.add(txtCodigo, g);
        g.gridx = 2; form.add(new JLabel("Nome:"), g);
        g.gridx = 3; form.add(txtNome, g);
        g.gridx = 4; form.add(new JLabel("Orçamento (R$):"), g);
        g.gridx = 5; form.add(txtOrcamento, g);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnAlterar = new JButton("Alterar selecionado");
        JButton btnExcluir = new JButton("Excluir selecionado");
        JButton btnLimpar = new JButton("Limpar");
        botoes.add(btnCadastrar);
        botoes.add(btnAlterar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);
        g.gridx = 0; g.gridy = 1; g.gridwidth = 6; form.add(botoes, g);

        add(form, BorderLayout.NORTH);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        btnCadastrar.addActionListener(e -> executar(() ->
                controller.cadastrarParticipante(txtCodigo.getText(), txtNome.getText(), txtOrcamento.getText())));
        btnAlterar.addActionListener(e -> executar(() ->
                controller.alterarParticipante(codigoSelecionado(), txtNome.getText(), txtOrcamento.getText())));
        btnExcluir.addActionListener(e -> executar(() -> controller.excluirParticipante(codigoSelecionado())));
        btnLimpar.addActionListener(e -> limpar());

        tabela.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (!e.getValueIsAdjusting() && linha >= 0) {
                txtCodigo.setText(modelo.getValueAt(linha, 0).toString());
                txtNome.setText(modelo.getValueAt(linha, 1).toString());
                txtOrcamento.setText(modelo.getValueAt(linha, 2).toString().replace("R$ ", ""));
            }
        });

        controller.adicionarOuvinte(this);
        planejamentoAlterado();
    }

    private int codigoSelecionado() throws ValidacaoException {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            throw new ValidacaoException("Selecione um participante na tabela.");
        }
        return (Integer) modelo.getValueAt(linha, 0);
    }

    private void executar(Acao acao) {
        try {
            acao.run();
            limpar();
        } catch (ValidacaoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpar() {
        txtCodigo.setText("");
        txtNome.setText("");
        txtOrcamento.setText("");
        tabela.clearSelection();
    }

    @Override
    public void planejamentoAlterado() {
        modelo.setRowCount(0);
        for (Participante p : controller.getParticipantes()) {
            modelo.addRow(new Object[]{p.getCodigo(), p.getNome(), Dinheiro.formatar(p.getOrcamentoCentavos())});
        }
    }

    /** Ação que pode lançar exceção de validação. */
    interface Acao {
        void run() throws ValidacaoException;
    }
}

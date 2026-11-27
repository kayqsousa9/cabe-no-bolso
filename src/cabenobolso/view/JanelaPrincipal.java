package cabenobolso.view;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.ValidacaoException;
import cabenobolso.persistence.PersistenciaException;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;

/** Janela principal com abas e menu Arquivo. */
public class JanelaPrincipal extends JFrame implements PlanejamentoController.Ouvinte {

    private final PlanejamentoController controller;
    private final JFileChooser chooser = new JFileChooser(new File("."));

    public JanelaPrincipal(PlanejamentoController controller) {
        super("Cabe no bolso - Planejador de despesas compartilhadas");
        this.controller = controller;
        chooser.setFileFilter(new FileNameExtensionFilter("Planejamento (*.cnb)", "cnb"));

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Participantes", new ParticipantesPanel(controller));
        abas.addTab("Despesas", new DespesasPanel(controller));
        abas.addTab("Resumo", new ResumoPanel(controller));
        abas.addTab("Simulador (extra)", new SimuladorPanel(controller));
        add(abas);

        setJMenuBar(criarMenu());
        controller.adicionarOuvinte(this);
        planejamentoAlterado();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 620);
        setLocationRelativeTo(null);
    }

    private JMenuBar criarMenu() {
        JMenuBar barra = new JMenuBar();
        JMenu arquivo = new JMenu("Arquivo");
        JMenuItem novo = new JMenuItem("Novo planejamento");
        JMenuItem renomear = new JMenuItem("Renomear planejamento");
        JMenuItem abrir = new JMenuItem("Abrir...");
        JMenuItem salvar = new JMenuItem("Salvar");
        JMenuItem salvarComo = new JMenuItem("Salvar como...");
        JMenuItem sair = new JMenuItem("Sair");
        arquivo.add(novo);
        arquivo.add(renomear);
        arquivo.addSeparator();
        arquivo.add(abrir);
        arquivo.add(salvar);
        arquivo.add(salvarComo);
        arquivo.addSeparator();
        arquivo.add(sair);
        barra.add(arquivo);

        novo.addActionListener(e -> {
            String nome = JOptionPane.showInputDialog(this, "Nome do novo planejamento:", "Passeio");
            if (nome != null) {
                controller.novoPlanejamento(nome);
            }
        });
        renomear.addActionListener(e -> {
            String nome = JOptionPane.showInputDialog(this, "Novo nome:", controller.getPlanejamento().getNome());
            if (nome != null) {
                try {
                    controller.getPlanejamento().setNome(nome);
                    planejamentoAlterado();
                } catch (ValidacaoException ex) {
                    erro(ex.getMessage());
                }
            }
        });
        abrir.addActionListener(e -> {
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    controller.carregar(chooser.getSelectedFile());
                    JOptionPane.showMessageDialog(this, "Planejamento carregado.");
                } catch (PersistenciaException ex) {
                    erro(ex.getMessage() + "\nO planejamento em uso foi preservado.");
                }
            }
        });
        salvar.addActionListener(e -> salvar(controller.getArquivoAtual()));
        salvarComo.addActionListener(e -> salvar(null));
        sair.addActionListener(e -> dispose());
        return barra;
    }

    private void salvar(File destino) {
        if (destino == null) {
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            destino = chooser.getSelectedFile();
            if (!destino.getName().toLowerCase().endsWith(".cnb")) {
                destino = new File(destino.getParentFile(), destino.getName() + ".cnb");
            }
        }
        try {
            controller.salvar(destino);
            planejamentoAlterado();
            JOptionPane.showMessageDialog(this, "Planejamento salvo em " + destino.getName());
        } catch (PersistenciaException ex) {
            erro(ex.getMessage());
        }
    }

    private void erro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void planejamentoAlterado() {
        File f = controller.getArquivoAtual();
        setTitle("Cabe no bolso - " + controller.getPlanejamento().getNome()
                + (f != null ? " [" + f.getName() + "]" : ""));
    }
}

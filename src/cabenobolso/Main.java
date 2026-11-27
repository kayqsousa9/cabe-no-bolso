package cabenobolso;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.persistence.ArquivoPersistencia;
import cabenobolso.view.JanelaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Ponto de entrada: monta Modelo-Visão-Controlador e abre a janela. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignorado) {
                // mantém o visual padrão
            }
            PlanejamentoController controller = new PlanejamentoController(new ArquivoPersistencia());
            new JanelaPrincipal(controller).setVisible(true);
        });
    }
}

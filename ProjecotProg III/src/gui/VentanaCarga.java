package gui;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

public class VentanaCarga extends JFrame {

    private static final long serialVersionUID = 1L;

    public VentanaCarga() {

        super("Banco Concurrente");

        JLabel lblCarga = new JLabel(
                "Cargando base de datos...",
                SwingConstants.CENTER);

        JProgressBar barraCarga = new JProgressBar();
        barraCarga.setIndeterminate(true);

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        panel.add(lblCarga, BorderLayout.NORTH);
        panel.add(barraCarga, BorderLayout.CENTER);

        add(panel);

        setSize(400, 150);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
    }
}
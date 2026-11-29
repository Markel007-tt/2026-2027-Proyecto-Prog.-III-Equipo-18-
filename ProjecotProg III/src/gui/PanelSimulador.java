
package gui;

import java.awt.BorderLayout;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

import domain.BancoSimulado;
import domain.HiloCajero;

public class PanelSimulador extends JPanel {

    private static final long serialVersionUID = 1L;

    private JComboBox<Integer> comboCajeros =
            new JComboBox<>(new Integer[] {2, 3, 4, 5});

    private JButton btnIniciar = new JButton("Iniciar simulación");
    private JTextArea registro = new JTextArea();
    private JLabel lblResultado = new JLabel("Esperando simulación...");

    public PanelSimulador() {

        setLayout(new BorderLayout(10, 10));

        // Panel superior con el selector y el botón.
        JPanel superior = new JPanel();
        superior.add(new JLabel("Número de cajeros:"));
        superior.add(comboCajeros);
        superior.add(btnIniciar);

        add(superior, BorderLayout.NORTH);

        // Zona donde se muestran las transferencias.
        registro.setEditable(false);
        add(new JScrollPane(registro), BorderLayout.CENTER);

        // Mostramos el resultado en la parte inferior.
        add(lblResultado, BorderLayout.SOUTH);

        btnIniciar.addActionListener(e -> iniciarSimulacion());
    }

    private void iniciarSimulacion() {

        int numCajeros = (Integer) comboCajeros.getSelectedItem();

        // Creamos un banco ficticio compartido por los cajeros.
        BancoSimulado banco = new BancoSimulado();

        registro.setText("");
        lblResultado.setText("Simulación en curso...");

        // Evitamos iniciar varias simulaciones simultáneamente.
        btnIniciar.setEnabled(false);
        comboCajeros.setEnabled(false);

        // Coordinamos los cajeros sin bloquear la interfaz.
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws InterruptedException {

                Thread[] hilos = new Thread[numCajeros];

                // Creamos un hilo por cada cajero.
                for (int i = 0; i < numCajeros; i++) {

                    HiloCajero cajero = new HiloCajero(
                        i + 1, 10, banco,
                        (id, mensaje) -> SwingUtilities.invokeLater(() -> {
                            registro.append(mensaje + "\n");
                            registro.setCaretPosition(
                                registro.getDocument().getLength());
                        }));

                    hilos[i] = new Thread(cajero);

                    // Iniciamos el hilo.
                    hilos[i].start();
                }

                // Esperamos a que terminen todos los cajeros.
                for (Thread hilo : hilos) {
                    hilo.join();
                }

                return null;
            }

            // Se ejecuta cuando termina la simulación.
            @Override
            protected void done() {

                try {
                    get();

                    // Recuperamos los saldos finales.
                    int[] estado = banco.obtenerEstado();
                    int total = estado[0] + estado[1];

                    // Comprobamos que no se ha perdido dinero,
                    // que los saldos son positivos o cero
                    // y que se han procesado todas las operaciones.
                    boolean correcto = 
                            total == 2 * BancoSimulado.SALDO_INICIAL
                            && estado[0] >= 0 && estado[1] >= 0
                            && estado[2] + estado[3] == numCajeros * 10;

                    lblResultado.setText(
                        "A: " + estado[0] + " € | B: " + estado[1]
                        + " € | Total: " + total + " € | "
                        + (correcto ? "Simulación correcta"
                                    : "Error en la simulación"));

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    lblResultado.setText("Simulación interrumpida.");

                } catch (ExecutionException e) {
                    lblResultado.setText("Error en la simulación.");

                } finally {

                    // Permitimos realizar otra simulación.
                    btnIniciar.setEnabled(true);
                    comboCajeros.setEnabled(true);
                }
            }
        };

        // Ejecutamos la simulación en segundo plano.
        worker.execute();
    }
}

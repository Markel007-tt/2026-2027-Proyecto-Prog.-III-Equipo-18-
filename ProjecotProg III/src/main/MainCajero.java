package main;

import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import db.GestorBD;
import domain.Usuario;
import gui.VentanaCajero;
import gui.VentanaCarga;

public class MainCajero {

	public static void main(String[] args) {

		SwingUtilities.invokeLater(() -> {

			// Ventana de carga mientras se abre la base de datos
			VentanaCarga ventanaCarga = new VentanaCarga();
			ventanaCarga.setVisible(true);

			// Hilo secundario para no bloquear la interfaz (igual que en Main)
			SwingWorker<List<Usuario>, Void> hiloCarga = new SwingWorker<List<Usuario>, Void>() {

				@Override
				protected List<Usuario> doInBackground() throws SQLException {
					GestorBD.conectar(Main.RUTA_BD); // Misma base de datos que el banco
					GestorBD.crearTablas();          // Por si el fichero acaba de crearse vacío
					return GestorBD.cargarUsuarios();
				}

				@Override
				protected void done() {
					try {
						List<Usuario> usuarios = get();

						// Cerramos la conexión con la BD al salir del programa
						Runtime.getRuntime().addShutdownHook(new Thread(() -> GestorBD.desconectar()));

						if (usuarios.isEmpty()) {
							// El cajero no crea datos de prueba: de eso se encarga el banco en su primer arranque
							JOptionPane.showMessageDialog(ventanaCarga,
									"La base de datos está vacía.\nAbre primero el banco (Main) para crear los datos.",
									"Sin datos", JOptionPane.WARNING_MESSAGE);
							GestorBD.desconectar();
						} else {
							new VentanaCajero(usuarios).setVisible(true);
						}

					} catch (InterruptedException e) {
						Thread.currentThread().interrupt();
						JOptionPane.showMessageDialog(ventanaCarga, "Se ha interrumpido la carga.");
						GestorBD.desconectar();

					} catch (ExecutionException e) {
						e.getCause().printStackTrace();
						JOptionPane.showMessageDialog(ventanaCarga,
								"No se ha podido abrir la base de datos:\n" + e.getCause().getMessage(),
								"Error de base de datos", JOptionPane.ERROR_MESSAGE);
						GestorBD.desconectar();

					} finally {
						ventanaCarga.dispose();
					}
				}
			};

			hiloCarga.execute();
		});
	}
}

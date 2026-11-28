package main;

import java.sql.SQLException;
import java.util.List;

import javax.swing.JOptionPane;

import db.GestorBD;
import domain.DatosPrueba;
import domain.Usuario;
import gui.VentanaLogin;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import gui.VentanaCarga;
public class Main {

	// Ruta del fichero de la base de datos (relativa a la carpeta del proyecto).
	// Si el fichero no existe, se crea solo en el primer arranque.
	private static final String RUTA_BD = "resources/db/banco.db";

	public static void main(String[] args) {

	    // Ejecutamos la interfaz gráfica en el hilo de Swing (EDT).
	    SwingUtilities.invokeLater(() -> {

	        // Creamos y mostramos la ventana de carga.
	        VentanaCarga ventanaCarga = new VentanaCarga();
	        ventanaCarga.setVisible(true);

	        // Creamos un hilo secundario para cargar la base de datos
	        // sin bloquear la interfaz gráfica.
	        SwingWorker<List<Usuario>, Void> hiloCarga =
	                new SwingWorker<List<Usuario>, Void>() {

	            // Método que se ejecuta en segundo plano.
	            @Override
	            protected List<Usuario> doInBackground() throws SQLException {

	                List<Usuario> usuarios;
			GestorBD.conectar(RUTA_BD); // Carga el driver y abre la conexión con el fichero de la base de datos
			GestorBD.crearTablas();     // Crea las tablas si todavía no existen (primer arranque)
			usuarios = GestorBD.cargarUsuarios(); // Lee de la base de datos los usuarios, sus cuentas y sus movimientos

			if (usuarios.isEmpty()) {
				// La base de datos está vacía: es el primer arranque. Creamos los datos de prueba
				// y los guardamos para que la próxima vez ya estén en la base de datos.
				usuarios = DatosPrueba.crearUsuarios();
				GestorBD.guardarUsuarios(usuarios);
			}
            // Devolvemos los usuarios cargados por el hilo secundario.
            return usuarios;
        }

        // Este método se ejecuta en el hilo de Swing
        // cuando termina la carga de la base de datos.
        @Override
        protected void done() {

            try {

                // Recuperamos los usuarios cargados.
                List<Usuario> usuarios = get();

                // Cerramos la conexión con la BD al salir del programa.
                Runtime.getRuntime().addShutdownHook(
                        new Thread(() -> GestorBD.desconectar()));

                // Abrimos la ventana de login.
                new VentanaLogin(usuarios).setVisible(true);

            } catch (InterruptedException e) {

                // Gestionamos una posible interrupción.
                Thread.currentThread().interrupt();

                JOptionPane.showMessageDialog(ventanaCarga,
                        "Se ha interrumpido la carga.");

                GestorBD.desconectar();

            } catch (ExecutionException e) {

                // Gestionamos los errores producidos en el hilo secundario.
                e.getCause().printStackTrace();

                JOptionPane.showMessageDialog(ventanaCarga,
                        "No se ha podido abrir la base de datos:\n"
                        + e.getCause().getMessage(),
                        "Error de base de datos",
                        JOptionPane.ERROR_MESSAGE);

                GestorBD.desconectar();

            } finally {

                // Cerramos la ventana de carga.
                ventanaCarga.dispose();
            }
        }
    };

    // Iniciamos la tarea en segundo plano.
    hiloCarga.execute();

});
}
}
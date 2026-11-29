package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import domain.Banco;
import domain.Cuenta;
import domain.ResultadoTransferencia;
import domain.Usuario;

// Cajero automático permite ingresar y retirar dinero sin abrir la aplicación del banco.
public class VentanaCajero extends JFrame {

	private static final long serialVersionUID = 1L;

	private List<Usuario> usuarios; // Todos los usuarios del banco (para comprobar el login)
	private Usuario usuario;        // Cliente que está usando el cajero (null si nadie)
	private String cantidadTexto = ""; // Lo escrito con el teclado, ej: "25,5"

	private CardLayout cartas = new CardLayout(); // Muestra una sola de las dos pantallas a la vez
	private JPanel contenedor = new JPanel(cartas);

	// Pantalla de identificación
	private JTextField txtUsuario = new JTextField(15);
	private JPasswordField txtContrasena = new JPasswordField(15);
	private JLabel lblErrorLogin = new JLabel(" ", SwingConstants.CENTER);

	// Pantalla de operaciones
	private JLabel lblSaludo = new JLabel();
	private JComboBox<String> cmbCuenta = new JComboBox<>(); // Solo IBAN y tipo: el saldo se enseña si se pide
	private JLabel lblPantalla = new JLabel("0 €", SwingConstants.RIGHT);
	private JLabel lblMensaje = new JLabel(" ", SwingConstants.CENTER);

	public VentanaCajero(List<Usuario> usuarios) {
		super("Cajero automático - Banco Concurrente");
		this.usuarios = usuarios;

		contenedor.add(crearPanelLogin(), "login");
		contenedor.add(crearPanelOperaciones(), "operaciones");
		add(contenedor);

		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(520, 640);
		setResizable(false);
		setLocationRelativeTo(null);
	}

	// ---------- Pantalla de identificación ----------

	private JPanel crearPanelLogin() {
		JLabel titulo = new JLabel("BIENVENIDO", SwingConstants.CENTER);
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 28f));
		lblErrorLogin.setForeground(Color.RED);

		// Pulsar Enter en un campo equivale a pulsar "Entrar"
		txtUsuario.addActionListener(e -> intentarLogin());
		txtContrasena.addActionListener(e -> intentarLogin());

		JPanel formulario = new JPanel(new GridLayout(0, 1, 5, 5));
		formulario.add(titulo);
		formulario.add(new JLabel("Identifícate para operar", SwingConstants.CENTER));
		formulario.add(new JLabel("Usuario"));
		formulario.add(txtUsuario);
		formulario.add(new JLabel("Contraseña"));
		formulario.add(txtContrasena);
		formulario.add(lblErrorLogin);
		formulario.add(boton("Entrar", () -> intentarLogin()));

		JPanel centro = new JPanel(new GridBagLayout()); // Centra el formulario en la ventana
		centro.add(formulario);
		return centro;
	}

	// Comprueba usuario y contraseña (igual que VentanaLogin); el administrador no puede usar el cajero
	private void intentarLogin() {
		String nombre = txtUsuario.getText().trim();
		String contrasena = new String(txtContrasena.getPassword());
		txtContrasena.setText("");

		for (Usuario u : usuarios) {
			if (u.getNombreUsuario().equalsIgnoreCase(nombre) && u.comprobarContrasena(contrasena)) {
				if (u.esAdmin()) {
					lblErrorLogin.setText("Los administradores no pueden usar el cajero");
				} else {
					iniciarSesion(u);
				}
				return;
			}
		}
		lblErrorLogin.setText("Usuario o contraseña incorrectos"); // Mismo mensaje para ambos fallos
	}

	private void iniciarSesion(Usuario u) {
		usuario = u;
		lblSaludo.setText("Hola, " + u.getNombreCompleto());
		cmbCuenta.removeAllItems();
		for (Cuenta c : u.getCuentas()) {
			cmbCuenta.addItem(c.getIban() + " (" + c.getTipo() + ")");
		}
		setCantidad("");
		txtUsuario.setText("");
		lblErrorLogin.setText(" ");
		cartas.show(contenedor, "operaciones");
	}

	private void cerrarSesion() {
		usuario = null;
		setCantidad("");
		cartas.show(contenedor, "login");
		txtUsuario.requestFocusInWindow();
	}

	// ---------- Pantalla de operaciones ----------

	private JPanel crearPanelOperaciones() {
		// Arriba: saludo y botón de salir
		JButton btnSalir = new JButton("Salir");
		btnSalir.addActionListener(e -> cerrarSesion());
		JPanel cabecera = new JPanel(new BorderLayout());
		cabecera.add(lblSaludo, BorderLayout.WEST);
		cabecera.add(btnSalir, BorderLayout.EAST);

		// La "pantalla" del cajero: fondo oscuro con la cantidad en letras verdes
		lblPantalla.setOpaque(true);
		lblPantalla.setBackground(new Color(15, 40, 30));
		lblPantalla.setForeground(new Color(120, 255, 160));
		lblPantalla.setFont(new Font(Font.MONOSPACED, Font.BOLD, 34));
		lblPantalla.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

		JPanel filaCuenta = new JPanel(new BorderLayout(10, 0));
		filaCuenta.add(new JLabel("Cuenta:"), BorderLayout.WEST);
		filaCuenta.add(cmbCuenta, BorderLayout.CENTER);

		JPanel zonaSuperior = new JPanel(new BorderLayout(0, 8));
		zonaSuperior.add(filaCuenta, BorderLayout.NORTH);
		zonaSuperior.add(lblPantalla, BorderLayout.CENTER);

		// Teclado numérico (4x3) y, a la derecha, cantidades rápidas
		JPanel teclado = new JPanel(new GridLayout(4, 3, 6, 6));
		for (String tecla : "789456123,0←".split("")) {
			teclado.add(boton(tecla, () -> pulsarTecla(tecla)));
		}
		JPanel atajos = new JPanel(new GridLayout(4, 1, 6, 6));
		atajos.setPreferredSize(new Dimension(130, 0));
		for (int cantidad : new int[] { 20, 50, 100 }) {
			atajos.add(boton(cantidad + " €", () -> setCantidad(String.valueOf(cantidad))));
		}
		atajos.add(boton("Borrar", () -> setCantidad("")));

		JPanel zonaTeclado = new JPanel(new BorderLayout(10, 0));
		zonaTeclado.add(teclado, BorderLayout.CENTER);
		zonaTeclado.add(atajos, BorderLayout.EAST);

		JPanel centro = new JPanel(new BorderLayout(0, 10));
		centro.add(zonaSuperior, BorderLayout.NORTH);
		centro.add(zonaTeclado, BorderLayout.CENTER);

		// Abajo: mensaje y botones de operación
		JPanel acciones = new JPanel(new GridLayout(1, 3, 10, 0));
		acciones.setPreferredSize(new Dimension(0, 55));
		acciones.add(boton("Ingresar", () -> operar(true)));
		acciones.add(boton("Retirar", () -> operar(false)));
		acciones.add(boton("Saldo", () -> consultarSaldo()));

		lblMensaje.setFont(lblMensaje.getFont().deriveFont(Font.BOLD, 13f));
		JPanel sur = new JPanel(new BorderLayout(0, 8));
		sur.add(lblMensaje, BorderLayout.NORTH);
		sur.add(acciones, BorderLayout.CENTER);

		JPanel panel = new JPanel(new BorderLayout(0, 10));
		panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
		panel.add(cabecera, BorderLayout.NORTH);
		panel.add(centro, BorderLayout.CENTER);
		panel.add(sur, BorderLayout.SOUTH);
		return panel;
	}

	// Crea un botón de letra grande que ejecuta la acción al pulsarlo
	private JButton boton(String texto, Runnable accion) {
		JButton boton = new JButton(texto);
		boton.setFont(boton.getFont().deriveFont(Font.BOLD, 20f));
		boton.setFocusPainted(false);
		boton.addActionListener(e -> accion.run());
		return boton;
	}

	// ---------- Teclado ----------

	// Añade un dígito o la coma a la cantidad, o borra el último carácter si la tecla es "←"
	private void pulsarTecla(String tecla) {
		String nueva;
		if (tecla.equals("←")) {
			nueva = cantidadTexto.isEmpty() ? "" : cantidadTexto.substring(0, cantidadTexto.length() - 1);
		} else {
			// Si solo hay un "0", el siguiente dígito lo sustituye (así no se escribe "05")
			String base = cantidadTexto.equals("0") && !tecla.equals(",") ? "" : cantidadTexto;
			nueva = base + tecla;
			if (nueva.equals(",")) {
				nueva = "0,"; // ",5" se escribe como "0,5"
			}
			// Formato de importe: hasta 7 cifras enteras y, si hay coma, hasta 2 decimales
			if (!nueva.matches("\\d{1,7}(,\\d{0,2})?")) {
				return;
			}
		}
		setCantidad(nueva);
	}

	// Cambia la cantidad escrita, la enseña en la pantalla y borra el mensaje anterior
	private void setCantidad(String texto) {
		cantidadTexto = texto;
		lblPantalla.setText((texto.isEmpty() ? "0" : texto) + " €");
		lblMensaje.setText(" ");
	}

	// ---------- Operaciones ----------

	// Ingresa (true) o retira (false) la cantidad escrita en la cuenta elegida
	private void operar(boolean ingresar) {
		Cuenta cuenta = cuentaElegida();
		if (cuenta == null) {
			return;
		}
		if (cantidadTexto.isEmpty()) {
			mensaje("Introduce una cantidad", false);
			return;
		}

		// El teclado solo deja escribir números válidos, así que parseDouble no puede fallar
		double cantidad = Double.parseDouble(cantidadTexto.replace(',', '.'));

		// Es el banco quien aplica las reglas y guarda en la base de datos
		ResultadoTransferencia resultado = ingresar ? Banco.depositar(cuenta, cantidad, "Ingreso en cajero")
				: Banco.retirar(cuenta, cantidad, "Retirada en cajero");

		if (resultado == ResultadoTransferencia.OK) {
			setCantidad("");
			mensaje((ingresar ? "Ingreso realizado" : "Retirada realizada") + ". Saldo actual: "
					+ String.format("%,.2f €", cuenta.getSaldo()), true);
		} else if (resultado == ResultadoTransferencia.SALDO_INSUFICIENTE) {
			mensaje("No hay saldo suficiente para retirar esa cantidad", false);
		} else if (resultado == ResultadoTransferencia.CANTIDAD_INVALIDA) {
			mensaje("La cantidad debe ser mayor que 0", false);
		} else {
			mensaje("La operación se ha hecho, pero no se ha podido guardar en la base de datos", false);
		}
	}

	// Enseña el saldo de la cuenta elegida (solo cuando el cliente lo pide)
	private void consultarSaldo() {
		Cuenta cuenta = cuentaElegida();
		if (cuenta != null) {
			mensaje("Saldo de " + cuenta.getIban() + ": " + String.format("%,.2f €", cuenta.getSaldo()), true);
		}
	}

	// Devuelve la cuenta elegida en el desplegable, o null (avisando) si el cliente no tiene ninguna
	private Cuenta cuentaElegida() {
		int posicion = cmbCuenta.getSelectedIndex();
		if (posicion == -1) {
			mensaje("No tienes ninguna cuenta", false);
			return null;
		}
		return usuario.getCuentas().get(posicion); // El desplegable sigue el mismo orden que la lista de cuentas
	}

	// Muestra un mensaje debajo de la pantalla: verde si todo ha ido bien, rojo si no
	private void mensaje(String texto, boolean correcto) {
		lblMensaje.setForeground(correcto ? new Color(0, 128, 0) : Color.RED);
		lblMensaje.setText(texto);
	}
}
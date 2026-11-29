package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import domain.Usuario;

// Pestaña "Mis datos": muestra la información personal del usuario que ha iniciado sesión.
// Solo se LEE: no se edita nada y nunca se muestra la contraseña.
public class PanelDatosPersonales extends JPanel {

	private static final long serialVersionUID = 1L;

	// Texto que se enseña cuando un dato está vacío (los usuarios de prueba no tienen datos personales)
	private static final String SIN_DATO = "No indicado";

	private Usuario usuario; // Usuario que ha iniciado sesión

	public PanelDatosPersonales(Usuario usuario) {
		this.usuario = usuario;
		setLayout(new BorderLayout());

		// Título grande arriba, con el nombre completo
		JLabel lblTitulo = new JLabel(usuario.getNombreCompleto(), SwingConstants.CENTER);
		lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 20f));
		lblTitulo.setBorder(BorderFactory.createEmptyBorder(20, 0, 5, 0));
		add(lblTitulo, BorderLayout.NORTH);

		// Formulario de solo lectura: etiqueta (en gris, a la izquierda) y valor (a la derecha)
		JPanel formulario = new JPanel(new GridBagLayout());
		anadirFila(formulario, 0, "Usuario:", usuario.getNombreUsuario());
		anadirFila(formulario, 1, "DNI:", usuario.getDni());
		anadirFila(formulario, 2, "Fecha de nacimiento:", usuario.getFechaNacimiento());
		anadirFila(formulario, 3, "Email:", usuario.getEmail());
		anadirFila(formulario, 4, "Teléfono:", usuario.getTelefono());
		anadirFila(formulario, 5, "Dirección:", usuario.getDireccion());
		anadirFila(formulario, 6, "Código postal:", usuario.getCodigoPostal());
		anadirFila(formulario, 7, "Ciudad:", usuario.getCiudad());
		anadirFila(formulario, 8, "Número de cuentas:", String.valueOf(usuario.getCuentas().size()));

		// El formulario va en un panel auxiliar para que quede centrado en la pestaña
		JPanel centro = new JPanel(new GridBagLayout());
		centro.add(formulario);
		add(centro, BorderLayout.CENTER);
	}

	// Añade una fila (etiqueta + valor) al formulario en la posición "fila".
	// Si el valor es null o está vacío, se muestra "No indicado" en gris.
	private void anadirFila(JPanel formulario, int fila, String etiqueta, String valor) {
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridy = fila;
		gbc.insets = new Insets(6, 10, 6, 10);

		// Columna izquierda: nombre del dato, en negrita y alineado a la derecha
		JLabel lblEtiqueta = new JLabel(etiqueta);
		lblEtiqueta.setFont(lblEtiqueta.getFont().deriveFont(Font.BOLD));
		gbc.gridx = 0;
		gbc.anchor = GridBagConstraints.EAST;
		formulario.add(lblEtiqueta, gbc);

		// Columna derecha: el valor
		JLabel lblValor;
		if (valor == null || valor.trim().isEmpty()) {
			lblValor = new JLabel(SIN_DATO);
			lblValor.setForeground(Color.GRAY); // En gris para distinguir que no hay dato
		} else {
			lblValor = new JLabel(valor);
		}
		gbc.gridx = 1;
		gbc.anchor = GridBagConstraints.WEST;
		formulario.add(lblValor, gbc);
	}
}
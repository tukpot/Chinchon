package proyectos.poo2022.chinchon.vista.vista2D;

import proyectos.poo2022.chinchon.enumerados.EstadoPrograma;
import proyectos.poo2022.chinchon.interactuar.Controlador;
import proyectos.poo2022.chinchon.modelo.Carta;
import proyectos.poo2022.chinchon.modelo.Jugador;
import proyectos.poo2022.chinchon.modelo.Mano;
import proyectos.poo2022.chinchon.vista.common.VistaBase;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.rmi.RemoteException;

public class Vista2D extends VistaBase {
	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JButton[] botonesCartasMano = new JButton[8];
	private JButton botonPila;
	private JButton botonMazo;
	private JButton botonAccion;
	private PanelRegistro panelRegistro;
	private JLabel labelJugadorActual;

	// lo cambian los callbacks de RMI y lo leen los botones en el EDT
	private volatile EstadoPrograma estadoActual = EstadoPrograma.ESPERANDO_LISTO_PARA_JUGAR;

	public Vista2D(Controlador controlador) {
		super(controlador);
		setFont(new Font("Monospaced", Font.PLAIN, 12));
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 800, 800);

		contentPane = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				try {
					Image backgroundImage = new ImageIcon(getClass().getResource("./imagenes/fondo.jpg")).getImage();
					g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		};
		contentPane.setOpaque(false);
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout());
		setContentPane(contentPane);

		// panel para el mazo y la pila en la parte superior
		JPanel panelMazoYPila = new JPanel(new FlowLayout(FlowLayout.CENTER, 100, 20));
		panelMazoYPila.setPreferredSize(new Dimension(540, 300));
		panelMazoYPila.setOpaque(false);
		contentPane.add(panelMazoYPila, BorderLayout.NORTH);

		botonMazo = new JButton("Mazo");
		botonMazo.setPreferredSize(new Dimension(200, 250));
		botonMazo.setFont(new Font("Monospaced", Font.BOLD, 14));
		botonMazo.setContentAreaFilled(false);
		botonMazo.setFocusPainted(false);
		botonMazo.addActionListener(e -> ejecutarAccionRemota(this::mazoPresionado));
		panelMazoYPila.add(botonMazo);

		botonPila = new JButton("Pila");
		botonPila.setPreferredSize(new Dimension(200, 250));
		botonPila.setFont(new Font("Monospaced", Font.BOLD, 14));
		botonPila.setContentAreaFilled(false);
		botonPila.setFocusPainted(false);
		botonPila.addActionListener(e -> ejecutarAccionRemota(this::pilaPresionada));
		panelMazoYPila.add(botonPila);

		// panel de acciones en el centro
		JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 100, 20));
		panelAcciones.setOpaque(false);
		panelAcciones.setPreferredSize(new Dimension(240, 100));
		contentPane.add(panelAcciones, BorderLayout.CENTER);

		labelJugadorActual = new JLabel("ESTÁ JUGANDO:");
		labelJugadorActual.setOpaque(true);
		panelAcciones.add(labelJugadorActual);

		botonAccion = new JButton("Listo para jugar");
		botonAccion.setPreferredSize(new Dimension(120, 60));
		botonAccion.addActionListener(e -> ejecutarAccionRemota(this::botonAccionPresionado));
		panelAcciones.add(botonAccion);

		JButton botonTop = new JButton("Top");
		botonTop.setFont(new Font("SansSerif", Font.PLAIN, 10));
		botonTop.setMargin(new Insets(2, 5, 2, 5)); // botón compacto
		botonTop.setFocusable(false);
		botonTop.addActionListener(e -> ejecutarAccionRemota(this::abrirTopJugadores));
		panelAcciones.add(botonTop, BorderLayout.WEST);

		// panel lateral con los mensajes de la partida
		panelRegistro = new PanelRegistro(getWidth() / 3);
		JPanel panelLateral = new JPanel(new BorderLayout());
		panelLateral.setBorder(new EmptyBorder(0, 0, 30, 0));
		panelLateral.setOpaque(false);
		panelLateral.add(panelRegistro, BorderLayout.CENTER);
		contentPane.add(panelLateral, BorderLayout.EAST);

		// Panel de botones de las cartas de la mano en la parte inferior
		JPanel panelBotones = new JPanel(new GridLayout(1, 8, 2, 0));
		panelBotones.setPreferredSize(new Dimension(540, 222));
		panelBotones.setOpaque(false);
		contentPane.add(panelBotones, BorderLayout.SOUTH);

		for (int i = 0; i < botonesCartasMano.length; i++) {
			JButton boton = new JButton();
			boton.setFont(new Font("Monospaced", Font.BOLD, 14));
			boton.setContentAreaFilled(false);
			boton.setFocusPainted(false);
			final int numeroBoton = i;
			boton.addActionListener(e -> ejecutarAccionRemota(() -> cartaManoPresionada(numeroBoton)));
			botonesCartasMano[i] = boton;
			panelBotones.add(boton);
		}

		setLocationRelativeTo(null);
	}

	@Override
	public void actualizarManoYPila() throws RemoteException {
		Jugador jugador = this.getJugador();
		if (jugador == null) {
			return;
		}
		Mano mano = jugador.getMano();
		Carta topePila = this.getTopePila();
		EstadoPrograma estado = this.estadoActual;
		boolean habilitarBoton = (mano.esCerrable() && estado == EstadoPrograma.DESCARTAR_O_CERRAR)
				|| estado == EstadoPrograma.ESPERANDO_LISTO_PARA_JUGAR;
		String titulo = "Chinchon 2D: " + jugador.getNombre() + ": " + jugador.getPuntos() + " puntos";

		// con los datos remotos ya obtenidos, se actualiza Swing en el EDT
		SwingUtilities.invokeLater(() -> {
			for (int i = 0; i <= 7; i++) {
				JButton boton = this.getBotonCarta(i);
				Carta cartaMano = mano.getCarta(i + 1);
				this.dibujarCarta(boton, cartaMano);
			}
			if (estado != EstadoPrograma.ESPERANDO_LISTO_PARA_JUGAR) {
				this.botonAccion.setText("Cerrar Ronda");
			}
			this.botonAccion.setEnabled(habilitarBoton);
			this.dibujarCarta(this.botonPila, topePila);
			this.dibujarCarta(this.botonMazo, null);
			setTitle(titulo);
		});
	}

	public void bloquear() throws RemoteException {
		this.setEstadoActual(EstadoPrograma.ESPERANDO_TURNO);
		String nombreJugadorActual = this.getNombreJugadorActual();
		SwingUtilities.invokeLater(() -> this.labelJugadorActual.setText("Es turno del jugador: " + nombreJugadorActual));
		panelRegistro.agregar(PanelRegistro.Tipo.ESPERA,
				"Turno de " + html(nombreJugadorActual), "Esperando su jugada...");
	}

	public void mostrarPuntos() throws RemoteException {
		panelRegistro.agregar(PanelRegistro.Tipo.PUNTOS,
				html(this.getNombreJugadorActual()) + " cerró la ronda", tablaPuntos());
	}

	private String tablaPuntos() throws RemoteException {
		StringBuilder tabla = new StringBuilder("<table cellpadding='1' cellspacing='0'>");
		for (Jugador jugador : this.getJugadores()) {
			tabla.append("<tr><td>").append(html(jugador.getNombre())).append("</td>")
					.append("<td align='right'>&nbsp;&nbsp;<b>").append(jugador.getPuntos()).append("</b> pts</td></tr>");
		}
		return tabla.append("</table>").toString();
	}

	private static String html(String texto) {
		return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}

	private void cartaManoPresionada(int numeroCarta) throws RemoteException {
		if (this.estadoActual == EstadoPrograma.DESCARTAR_O_CERRAR) {
			this.descartar(numeroCarta + 1);
		}
	}

	private void botonAccionPresionado() throws RemoteException {
		// dependiendo de el estado actual del programa, hace cosas distintas
		switch ((EstadoPrograma) this.estadoActual) {
			default:

				break;

			case ESPERANDO_LISTO_PARA_JUGAR:
				this.setListoParaJugar(true);
				break;

			case DESCARTAR_O_CERRAR:
				this.terminarRonda();
				break;

		}
	}

	private JButton getBotonCarta(int indice) {
		if (indice >= 0 && indice <= 7) {
			return botonesCartasMano[indice];
		} else {
			throw new IllegalArgumentException("Índice de carta fuera de rango: " + indice);
		}
	}

	private void dibujarCarta(JButton boton, Carta carta) {
		String nombreArchivo;
		if (carta == null) {
			nombreArchivo = "./imagenes/cartas/volteada.png";
		} else {
			nombreArchivo = "./imagenes/cartas/" + carta.getImageName();
		}

		java.net.URL url = getClass().getResource(nombreArchivo);
		int ancho = boton.getWidth();
		int alto = boton.getHeight();

		if (ancho <= 0 || alto <= 0) {
			ancho = 90;
			alto = 130;
		}

		if (url != null) {
			ImageIcon iconoOriginal = new ImageIcon(url);
			Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);

			boton.setText("");
			boton.setIcon(new ImageIcon(imagenEscalada));
		} else {
			System.err.println("No se encontró la imagen: " + nombreArchivo);
			boton.setText("X");
		}
	}

	private void setEstadoActual(EstadoPrograma nuevoEstado) {
		this.estadoActual = nuevoEstado;
	}

	private void mazoPresionado() throws RemoteException {
		if (this.estadoActual != EstadoPrograma.ELIGIENDO_MAZO_O_PILA)
			return;
		this.tomarTopeMazo();
	}

	private void pilaPresionada() throws RemoteException {
		if (this.estadoActual != EstadoPrograma.ELIGIENDO_MAZO_O_PILA)
			return;
		this.tomarTopePilaDescarte();
	}

	@Override
	public void tomarDeMazoOPila() {
		panelRegistro.agregar(PanelRegistro.Tipo.TU_TURNO, "¡Es tu turno!",
				"Tomá una carta del mazo o de la pila.");
		SwingUtilities.invokeLater(() -> this.labelJugadorActual.setText("¡ES TU TURNO!"));
		this.setEstadoActual(EstadoPrograma.ELIGIENDO_MAZO_O_PILA);
	}

	@Override
	public void descartarOCerrar() {
		panelRegistro.agregar(PanelRegistro.Tipo.TU_TURNO, "Descartá una carta",
				"Hacé clic en una carta de tu mano para descartarla, o cerrá la ronda si tu mano lo permite.");

		this.setEstadoActual(EstadoPrograma.DESCARTAR_O_CERRAR);
	}

	@Override
	public void ganar() throws RemoteException {
		panelRegistro.agregar(PanelRegistro.Tipo.VICTORIA, "¡Ganaste la partida!",
				"Puntajes finales:" + tablaPuntos());
		this.setEstadoActual(EstadoPrograma.GANO);
	}

	@Override
	public void jugadorGano(String nombre) throws RemoteException {
		panelRegistro.agregar(PanelRegistro.Tipo.INFO, html(nombre) + " ganó la partida",
				"Puntajes finales:" + tablaPuntos());
	}

	@Override
	public void jugadorPerdio(String nombre) {
		panelRegistro.agregar(PanelRegistro.Tipo.INFO, html(nombre) + " quedó fuera",
				"Llegó a 100 puntos y ya no juega esta partida.");
	}

	@Override
	public void perder() {
		panelRegistro.agregar(PanelRegistro.Tipo.DERROTA, "Perdiste la partida",
				"Llegaste a 100 puntos y quedaste fuera. ¡Suerte la próxima!");
		this.setEstadoActual(EstadoPrograma.PERDIO);
		SwingUtilities.invokeLater(() -> {
			this.labelJugadorActual.setText("Quedaste fuera de la partida");
			this.botonAccion.setEnabled(false);
		});
	}

	@Override
	protected void mostrarError(String mensaje) {
		panelRegistro.agregar(PanelRegistro.Tipo.ERROR, "Error", html(mensaje));
	}

	public void logicaInicioAdicional() {
		// no hacer nada xD
	}

	public void sesionIniciada(String nombreJugador) {
		setTitle("Chinchon 2D: " + nombreJugador + ": 0 puntos");
		panelRegistro.agregar(PanelRegistro.Tipo.INFO, "¡Hola, " + html(nombreJugador) + "!",
				"Presioná «Listo para jugar» para empezar.");
		setVisible(true);
	}

	public void esperarNuevaRonda() {
		this.setEstadoActual(EstadoPrograma.ESPERANDO_LISTO_PARA_JUGAR);
		SwingUtilities.invokeLater(() -> {
			this.botonAccion.setText("Listo para jugar");
			this.botonAccion.setEnabled(true);
		});
		panelRegistro.agregar(PanelRegistro.Tipo.INFO, "Nueva ronda",
				"Presioná «Listo para jugar» cuando estés listo.");
	}

	@Override
	public void esperarNuevaPartida() {
		this.setEstadoActual(EstadoPrograma.ESPERANDO_LISTO_PARA_JUGAR);
		SwingUtilities.invokeLater(() -> {
			this.labelJugadorActual.setText("Esperando nueva partida");
			this.botonAccion.setText("Listo para jugar");
			this.botonAccion.setEnabled(true);
		});
		panelRegistro.agregar(PanelRegistro.Tipo.INFO, "Nueva partida",
				"Presioná «Listo para jugar» para jugar otra.");
	}

	public void abrirTopJugadores() throws RemoteException {
		String topJugadores = this.getJugadoresTopString();
		String ejemploTop = topJugadores;
		MiniTopJugadores ventanaTop = new MiniTopJugadores(ejemploTop);
		ventanaTop.setVisible(true);
	}
}

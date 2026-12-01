package proyectos.poo2022.chinchon.vista.vista2D;

import java.awt.*;
import java.rmi.RemoteException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import proyectos.poo2022.chinchon.enumerados.EstadoPrograma;
import proyectos.poo2022.chinchon.interactuar.Controlador;
import proyectos.poo2022.chinchon.modelo.Carta;
import proyectos.poo2022.chinchon.modelo.Jugador;
import proyectos.poo2022.chinchon.modelo.Mano;
import proyectos.poo2022.chinchon.vista.common.VistaBase;

public class Vista2D extends VistaBase {
	private static final long serialVersionUID = 1L;
	private static final String IMAGEN_FONDO = "imagenes/fondo.jpg";
	private static final String CARPETA_CARTAS = "imagenes/cartas/";
	/** Máximo de cartas en la mano: las 7 que se reparten más la que se toma. */
	private static final int CARTAS_EN_MANO = 8;
	private JPanel contentPane;
	private JButton[] botonesCartasMano = new JButton[CARTAS_EN_MANO];
	private JButton botonPila;
	private JButton botonMazo;
	private JButton botonAccion;
	private PanelRegistro panelRegistro;
	private JLabel labelJugadorActual;

	// lo cambian los callbacks de RMI y lo leen los botones en el EDT
	private volatile EstadoPrograma estadoActual = EstadoPrograma.ESPERANDO_LISTO_PARA_JUGAR;

	public Vista2D(Controlador controlador) {
		super(controlador);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 800, 800);

		contentPane = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Image fondo = Imagenes.get(IMAGEN_FONDO);
				if (fondo != null) {
					g.drawImage(fondo, 0, 0, getWidth(), getHeight(), this);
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
		panelAcciones.add(botonTop);

		// panel lateral con los mensajes de la partida
		panelRegistro = new PanelRegistro(getWidth() / 3);
		JPanel panelLateral = new JPanel(new BorderLayout());
		panelLateral.setBorder(new EmptyBorder(0, 0, 30, 0));
		panelLateral.setOpaque(false);
		panelLateral.add(panelRegistro, BorderLayout.CENTER);
		contentPane.add(panelLateral, BorderLayout.EAST);

		// Panel de botones de las cartas de la mano en la parte inferior
		JPanel panelBotones = new JPanel(new GridLayout(1, CARTAS_EN_MANO, 2, 0));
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
			for (int i = 0; i < CARTAS_EN_MANO; i++) {
				// getCarta empieza en 1 y devuelve null si no hay carta en esa posición
				this.dibujarCarta(this.botonesCartasMano[i], mano.getCarta(i + 1));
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
				"Turno de " + Html.escapar(nombreJugadorActual), "Esperando su jugada...");
	}

	public void mostrarPuntos() throws RemoteException {
		panelRegistro.agregar(PanelRegistro.Tipo.PUNTOS,
				Html.escapar(this.getNombreJugadorActual()) + " cerró la ronda", tablaPuntos());
	}

	private String tablaPuntos() throws RemoteException {
		StringBuilder tabla = new StringBuilder("<table cellpadding='1' cellspacing='0'>");
		for (Jugador jugador : this.getJugadores()) {
			tabla.append("<tr><td>").append(Html.escapar(jugador.getNombre())).append("</td>")
					.append("<td align='right'>&nbsp;&nbsp;<b>").append(jugador.getPuntos()).append("</b> pts</td></tr>");
		}
		return tabla.append("</table>").toString();
	}

	private void cartaManoPresionada(int numeroCarta) throws RemoteException {
		if (this.estadoActual == EstadoPrograma.DESCARTAR_O_CERRAR) {
			this.descartar(numeroCarta + 1);
		}
	}

	private void botonAccionPresionado() throws RemoteException {
		// dependiendo de el estado actual del programa, hace cosas distintas
		switch (this.estadoActual) {
			case ESPERANDO_LISTO_PARA_JUGAR:
				this.setListoParaJugar(true);
				break;

			case DESCARTAR_O_CERRAR:
				this.terminarRonda();
				break;

			default:
				break;
		}
	}

	private void dibujarCarta(JButton boton, Carta carta) {
		String ruta = CARPETA_CARTAS + (carta == null ? "volteada.png" : carta.getImageName());
		int ancho = boton.getWidth();
		int alto = boton.getHeight();

		if (ancho <= 0 || alto <= 0) {
			ancho = 90;
			alto = 130;
		}

		ImageIcon icono = Imagenes.getEscalada(ruta, ancho, alto);
		if (icono != null) {
			boton.setText("");
			boton.setIcon(icono);
		} else {
			boton.setIcon(null);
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
		panelRegistro.agregar(PanelRegistro.Tipo.INFO, Html.escapar(nombre) + " ganó la partida",
				"Puntajes finales:" + tablaPuntos());
	}

	@Override
	public void jugadorPerdio(String nombre) {
		panelRegistro.agregar(PanelRegistro.Tipo.INFO, Html.escapar(nombre) + " quedó fuera",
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
		panelRegistro.agregar(PanelRegistro.Tipo.ERROR, "Error", Html.escapar(mensaje));
	}

	public void logicaInicioAdicional() {
		// esta vista no necesita nada más al arrancar
	}

	public void sesionIniciada(String nombreJugador) {
		setTitle("Chinchon 2D: " + nombreJugador + ": 0 puntos");
		panelRegistro.agregar(PanelRegistro.Tipo.INFO, "¡Hola, " + Html.escapar(nombreJugador) + "!",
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
		MiniTopJugadores ventanaTop = new MiniTopJugadores(this.getJugadoresTopString());
		ventanaTop.setVisible(true);
	}
}

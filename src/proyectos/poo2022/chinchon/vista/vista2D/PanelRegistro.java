package proyectos.poo2022.chinchon.vista.vista2D;

import java.awt.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.View;

/**
 * Panel lateral que muestra los mensajes de la partida como tarjetas,
 * cada una con un color según el tipo de mensaje.
 */
public class PanelRegistro extends JPanel {
	private static final long serialVersionUID = 1L;
	private static final int MAX_MENSAJES = 40;
	private static final Color FONDO = new Color(20, 15, 10, 205);
	private static final Color BORDE = new Color(255, 255, 255, 45);
	private static final Color TEXTO = new Color(235, 230, 220);
	private static final Color TITULO_PANEL = new Color(240, 215, 150);

	public enum Tipo {
		TU_TURNO(new Color(240, 190, 50)),
		ESPERA(new Color(120, 165, 230)),
		INFO(new Color(190, 190, 190)),
		PUNTOS(new Color(110, 200, 200)),
		VICTORIA(new Color(95, 205, 120)),
		DERROTA(new Color(230, 95, 85)),
		ERROR(new Color(255, 140, 60));

		private final Color color;

		Tipo(Color color) {
			this.color = color;
		}
	}

	private final JPanel lista;
	private final JScrollPane scroll;
	private final int anchoTexto;
	private String ultimoMensaje;

	public PanelRegistro(int ancho) {
		super(new BorderLayout());
		setOpaque(false);
		setBorder(new EmptyBorder(14, 12, 14, 12));
		setPreferredSize(new Dimension(ancho, 0));
		// ancho menos márgenes del panel (24), barra de scroll (8 + 6) y tarjeta (24)
		this.anchoTexto = ancho - 64;

		JLabel titulo = new JLabel("Partida");
		titulo.setFont(new Font("SansSerif", Font.BOLD, 17));
		titulo.setForeground(TITULO_PANEL);
		titulo.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE),
				new EmptyBorder(0, 4, 8, 4)));
		add(titulo, BorderLayout.NORTH);

		lista = new JPanel();
		lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
		lista.setOpaque(false);
		lista.setBorder(new EmptyBorder(0, 0, 0, 6)); // aire para la barra de scroll

		// envoltorio para que las tarjetas queden arriba y no se estiren
		JPanel envoltorio = new JPanel(new BorderLayout());
		envoltorio.setOpaque(false);
		envoltorio.add(lista, BorderLayout.NORTH);

		scroll = new JScrollPane(envoltorio);
		scroll.setOpaque(false);
		scroll.getViewport().setOpaque(false);
		// el modo por defecto (blit) deja manchas con fondos translúcidos
		scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
		scroll.setBorder(new EmptyBorder(10, 0, 0, 0));
		scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		estilizarBarra(scroll.getVerticalScrollBar());
		add(scroll, BorderLayout.CENTER);
	}

	/** Agrega un mensaje con título y cuerpo (el cuerpo puede contener HTML). */
	public void agregar(Tipo tipo, String titulo, String cuerpo) {
		String clave = tipo + "|" + titulo + "|" + cuerpo;
		SwingUtilities.invokeLater(() -> {
			// evita repetir el mismo mensaje varias veces seguidas
			if (clave.equals(ultimoMensaje)) {
				return;
			}
			ultimoMensaje = clave;

			if (lista.getComponentCount() >= MAX_MENSAJES * 2) {
				lista.remove(0); // tarjeta
				lista.remove(0); // separador
			}
			lista.add(new Tarjeta(tipo, titulo, cuerpo, anchoTexto));
			lista.add(Box.createVerticalStrut(8));
			lista.revalidate();
			repaint();
			SwingUtilities.invokeLater(() -> {
				JScrollBar barra = scroll.getVerticalScrollBar();
				barra.setValue(barra.getMaximum());
			});
		});
	}

	public void agregar(Tipo tipo, String titulo) {
		agregar(tipo, titulo, null);
	}

	public void limpiar() {
		SwingUtilities.invokeLater(() -> {
			lista.removeAll();
			ultimoMensaje = null;
			lista.revalidate();
			repaint();
		});
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(FONDO);
		g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
		g2.setColor(BORDE);
		g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
		g2.dispose();
		super.paintComponent(g);
	}

	private static void estilizarBarra(JScrollBar barra) {
		barra.setOpaque(false);
		barra.setUnitIncrement(16);
		barra.setPreferredSize(new Dimension(8, 0));
		barra.setUI(new BasicScrollBarUI() {
			@Override
			protected JButton createDecreaseButton(int orientation) {
				return botonVacio();
			}

			@Override
			protected JButton createIncreaseButton(int orientation) {
				return botonVacio();
			}

			@Override
			protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
				// sin riel: solo se ve el "pulgar"
			}

			@Override
			protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
				if (r.isEmpty()) {
					return;
				}
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(new Color(255, 255, 255, 70));
				g2.fillRoundRect(r.x + 1, r.y, r.width - 2, r.height, 6, 6);
				g2.dispose();
			}

			private JButton botonVacio() {
				JButton boton = new JButton();
				boton.setPreferredSize(new Dimension(0, 0));
				return boton;
			}
		});
	}

	/** Un mensaje individual: franja de color a la izquierda, título y cuerpo. */
	private static class Tarjeta extends JPanel {
		private static final long serialVersionUID = 1L;
		private final Color color;

		Tarjeta(Tipo tipo, String titulo, String cuerpo, int anchoTexto) {
			super(new BorderLayout());
			this.color = tipo.color;
			setOpaque(false);
			setBorder(new EmptyBorder(8, 14, 9, 10));
			setAlignmentX(Component.LEFT_ALIGNMENT);

			String hex = String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
			StringBuilder html = new StringBuilder("<html>");
			html.append("<b style='color:").append(hex).append("; font-size:11px'>").append(titulo).append("</b>");
			if (cuerpo != null && !cuerpo.isEmpty()) {
				html.append("<div style='margin-top:3px'>").append(cuerpo).append("</div>");
			}
			html.append("</html>");

			JLabel etiqueta = new JLabel(html.toString());
			etiqueta.setFont(new Font("SansSerif", Font.PLAIN, 12));
			etiqueta.setForeground(TEXTO);
			// el "width" de CSS en Swing no es en píxeles reales: se calcula
			// el alto que necesita el texto para el ancho exacto disponible
			View vista = (View) etiqueta.getClientProperty(BasicHTML.propertyKey);
			vista.setSize(anchoTexto, 0);
			int alto = (int) Math.ceil(vista.getPreferredSpan(View.Y_AXIS));
			etiqueta.setPreferredSize(new Dimension(anchoTexto, alto));
			add(etiqueta, BorderLayout.CENTER);
		}

		@Override
		public Dimension getMaximumSize() {
			// que BoxLayout no estire la tarjeta en alto
			return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 28));
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
			g2.setColor(color);
			g2.fillRoundRect(0, 0, 4, getHeight(), 4, 4);
			g2.dispose();
			super.paintComponent(g);
		}
	}
}

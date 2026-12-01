package proyectos.poo2022.chinchon.vista.vista2D;

import java.awt.Image;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.ImageIcon;

/**
 * Carga cada imagen de la vista una sola vez y guarda las versiones escaladas.
 *
 * Las rutas son relativas a este paquete ("imagenes/..."), así que funcionan
 * igual desde bin/ que desde un .jar.
 */
final class Imagenes {
	private static final int MAX_ESCALADAS = 200;

	private static final Map<String, Image> originales = new HashMap<>();

	// LRU: si se redimensiona mucho la ventana no se acumulan tamaños viejos
	private static final Map<String, ImageIcon> escaladas = new LinkedHashMap<String, ImageIcon>(16, 0.75f, true) {
		private static final long serialVersionUID = 1L;

		@Override
		protected boolean removeEldestEntry(Map.Entry<String, ImageIcon> masVieja) {
			return size() > MAX_ESCALADAS;
		}
	};

	private Imagenes() {
	}

	/** La imagen en su tamaño original, o null si no existe. */
	static synchronized Image get(String ruta) {
		if (!originales.containsKey(ruta)) {
			URL url = Imagenes.class.getResource(ruta);
			if (url == null) {
				System.err.println("No se encontró la imagen: " + ruta);
			}
			originales.put(ruta, url == null ? null : new ImageIcon(url).getImage());
		}
		return originales.get(ruta);
	}

	/** La imagen escalada a ancho x alto, o null si no existe. */
	static synchronized ImageIcon getEscalada(String ruta, int ancho, int alto) {
		String clave = ruta + "@" + ancho + "x" + alto;
		if (!escaladas.containsKey(clave)) {
			Image original = get(ruta);
			escaladas.put(clave, original == null ? null
					: new ImageIcon(original.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH)));
		}
		return escaladas.get(clave);
	}
}

package proyectos.poo2022.chinchon.vista.vista2D;

/** Ayuda para armar los textos HTML que muestran los JLabel de la vista. */
final class Html {

	private Html() {
	}

	/** Escapa un texto (por ejemplo un nombre de jugador) para meterlo en HTML. */
	static String escapar(String texto) {
		if (texto == null) {
			return "";
		}
		return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}

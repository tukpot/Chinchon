package proyectos.poo2022.chinchon.modelo;

public class PilaCartas extends ConjuntoCartas {
	private static final long serialVersionUID = 1L;

	public Carta tomarCartaTope() {
		return this.tomarCarta(this.getCantidadCartas());
	}

	public Carta getTope() {
		if (this.getCantidadCartas() > 0)
			return this.getCarta(this.getCantidadCartas());
		return null;
	}
}

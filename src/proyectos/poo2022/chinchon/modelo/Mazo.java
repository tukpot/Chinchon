package proyectos.poo2022.chinchon.modelo;

import java.util.Collections;
import java.util.List;

import proyectos.poo2022.chinchon.enumerados.Palo;

public class Mazo extends PilaCartas {
	private static final long serialVersionUID = 1L;

	public Mazo() {
		super();
		for (int i = 1; i <= 12; i++) {
			Carta cartaAñadir = new Carta(Palo.BASTO, i);
			this.añadirCarta(cartaAñadir);
		}

		for (int i = 1; i <= 12; i++) {
			Carta cartaAñadir = new Carta(Palo.COPA, i);
			this.añadirCarta(cartaAñadir);
		}

		for (int i = 1; i <= 12; i++) {
			Carta cartaAñadir = new Carta(Palo.ESPADA, i);
			this.añadirCarta(cartaAñadir);
		}

		for (int i = 1; i <= 12; i++) {
			Carta cartaAñadir = new Carta(Palo.ORO, i);
			this.añadirCarta(cartaAñadir);
		}

		// for (int i = 1; i <= 2; i++) {
		// Carta cartaAñadir = new Carta(Palo.COMODIN, 50);
		// this.añadirCarta(cartaAñadir);
		// }
	}

	public void barajar() {
		Collections.shuffle(this.getCartas());
	}

	public void repartir(List<Jugador> jugadoresIn, int cantidadCartas) {
		for (Jugador jugador : jugadoresIn) {
			for (int c = 0; c < cantidadCartas; c++) {
				jugador.tomarCartaMazo(this);
			}
		}
	}

	/**
	 * Rearma el mazo con las cartas de la pila de descarte, menos su tope, que
	 * queda en la pila. El mazo resultante se baraja.
	 */
	public void reutilizarPilaDescarte(PilaCartas pilaDescarte) {
		if (pilaDescarte.getCantidadCartas() < 2)
			return;

		Carta tope = pilaDescarte.tomarCartaTope();
		while (pilaDescarte.getCantidadCartas() > 0) {
			this.añadirCarta(pilaDescarte.tomarCartaTope());
		}
		pilaDescarte.añadirCarta(tope);
		this.barajar();
	}

}

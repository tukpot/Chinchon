package proyectos.poo2022.chinchon.modelo;

import java.util.Collections;
import java.util.List;

import proyectos.poo2022.chinchon.enumerados.Palo;

public class Mazo extends PilaCartas {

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

	public void reutilizarPilaDescarte() {

	}

}

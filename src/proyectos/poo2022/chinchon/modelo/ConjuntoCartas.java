package proyectos.poo2022.chinchon.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class ConjuntoCartas implements Serializable {
	private static final long serialVersionUID = 1L;

	private ArrayList<Carta> cartas = new ArrayList<Carta>();

	public ConjuntoCartas() {
	}

	public void añadirCarta(Carta cartaIn) {
		this.cartas.add(cartaIn);
	}

	protected ArrayList<Carta> getCartas() {
		return this.cartas;
	}

	public int getCantidadCartas() {
		return this.cartas.size();
	}

	public Carta getCarta(int posicionCarta) {
		if (posicionCarta < 1) {
			return null;
		}
		if (posicionCarta > this.getCantidadCartas()) {
			return null;
		}
		return this.cartas.get(posicionCarta - 1);
	}

	public void transferirCarta(int posicionCarta, ConjuntoCartas receptor) {
		receptor.añadirCarta(this.cartas.get(posicionCarta - 1));
		this.cartas.remove(posicionCarta - 1);
	}

	public Carta tomarCarta(int posicionCarta) {
		Carta devolver = this.cartas.get(posicionCarta - 1);
		this.cartas.remove(posicionCarta - 1);
		return devolver;
	}

	public void ordenarCartas() {
		Collections.sort(this.getCartas(), new Comparator<Carta>() {
			public int compare(Carta carta1, Carta carta2) {
				if (carta1.getNumero() == carta2.getNumero())
					return 0;
				return carta1.getNumero() < carta2.getNumero() ? -1 : 1;
			}
		});
	}

	public String toString() {
		if (this.getCantidadCartas() == 0) {
			return "[NO HAY CARTAS]";
		}
		String result = "";
		for (int i = 1; i <= this.getCantidadCartas(); i++) {
			result += i + ". " + this.getCarta(i).toString() + "\n";
		}
		return result;
	}

	public void quitarCarta(Carta cartaAQuitar) {
		this.getCartas().remove(cartaAQuitar);
	}

	public ArrayList<Carta> getCopiaArrayList() {
		return new ArrayList<Carta>(cartas);
	}
}

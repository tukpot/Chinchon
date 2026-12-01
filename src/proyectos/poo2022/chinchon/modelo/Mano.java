package proyectos.poo2022.chinchon.modelo;

import java.util.Comparator;
import java.util.List;

import proyectos.poo2022.chinchon.utilidades.ComprobadorMano;

public class Mano extends ConjuntoCartas {
	private static final long serialVersionUID = 1L;

	public static final int CARTAS_POR_MANO = 7;

	public boolean esCerrable() {

		return ComprobadorMano.esManoCerrable(this.getCopiaArrayList()).esCerrable;
	}

	/**
	 * Quita de la mano la carta de corte (la que sobra para cerrar) y la
	 * devuelve, para que vaya a la pila de descarte.
	 */
	public Carta cerrarMano() {
		ResultadoCierre resultadoCierre = ComprobadorMano.esManoCerrable(this.getCopiaArrayList());
		if (!resultadoCierre.esCerrable)
			throw new IllegalStateException("La mano no es cerrable.");

		this.quitarCarta(resultadoCierre.cartaCorte);
		return resultadoCierre.cartaCorte;
	}

	/**
	 * Suma de los números de las cartas que no forman parte de ningún juego.
	 */
	public int sumarCartasSinLigar() {
		return ComprobadorMano.sumarCartasNoUsadas(this.getCopiaArrayList());
	}

	/**
	 * Puntos que suma quien cerró la ronda: las cartas sin ligar, o -10 si las
	 * ligó todas.
	 */
	public int calcularPuntajeCierre() {
		int puntosPorSobra = this.sumarCartasSinLigar();
		if (puntosPorSobra == 0)
			return -10;
		return puntosPorSobra;
	}

	public boolean esChinchon() {
		List<Carta> cartas = this.getCopiaArrayList();
		if (cartas.size() != CARTAS_POR_MANO)
			return false;

		cartas.sort(Comparator.comparingInt(Carta::getNumero));
		for (int i = 1; i < cartas.size(); i++) {
			Carta cartaAnterior = cartas.get(i - 1);
			Carta cartaActual = cartas.get(i);
			if (cartaActual.getPalo() != cartaAnterior.getPalo())
				return false;
			if (cartaActual.getNumero() != cartaAnterior.getNumero() + 1)
				return false;
		}
		return true;
	}

	public String toString() {
		String textoSalida = "";
		for (int i = 1; i <= this.getCantidadCartas(); i++) {
			textoSalida = textoSalida + String.valueOf(i) + ". ";
			textoSalida = textoSalida + this.getCarta(i).toString();
			textoSalida = textoSalida + "\n";
		}
		return textoSalida;
	}

	public static Mano arrayToMano(List<Carta> cartas) {
		Mano resultado = new Mano();
		for (int i = 0; i < cartas.size(); i++) {
			resultado.añadirCarta(cartas.get(i));
		}
		return resultado;
	}

}

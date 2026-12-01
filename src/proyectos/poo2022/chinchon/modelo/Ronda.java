package proyectos.poo2022.chinchon.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Una ronda de chinchón: mazo, pila de descarte, turnos y la fase del turno
 * actual. Las acciones devuelven false (y no cambian nada) si no son válidas
 * para el jugador o la fase del turno.
 */
public class Ronda {
	private enum Fase {
		TOMAR,
		DESCARTAR_O_CERRAR,
		TERMINADA
	}

	private Mazo mazo = new Mazo();
	private PilaCartas pilaDescarte = new PilaCartas();
	private int jugadorActual;
	private List<Jugador> jugadores;
	private Fase fase = Fase.TOMAR;

	public Ronda(int jugadorMano, List<Jugador> jugadores) {
		this.jugadorActual = jugadorMano;
		this.jugadores = new ArrayList<>(jugadores);
		this.resetManos();
		this.mazo.barajar(); // Comentar para pruebas
		this.mazo.repartir(this.jugadores, Mano.CARTAS_POR_MANO);
		this.pilaDescarte.añadirCarta(this.mazo.tomarCartaTope());
	}

	private void resetManos() {
		for (Jugador jugador : this.jugadores) {
			jugador.resetMano();
		}
	}

	public Jugador getJugadorActual() {
		return this.jugadores.get(jugadorActual);
	}

	public List<Jugador> getJugadores() {
		return Collections.unmodifiableList(this.jugadores);
	}

	public boolean estaTerminada() {
		return this.fase == Fase.TERMINADA;
	}

	private void siguienteTurno() {
		this.jugadorActual = (this.jugadorActual + 1) % this.jugadores.size();
		this.fase = Fase.TOMAR;
	}

	private boolean esSuTurnoEnFase(Jugador jugador, Fase faseEsperada) {
		return this.fase == faseEsperada && jugador == this.getJugadorActual();
	}

	public Carta getTopePila() {
		return this.pilaDescarte.getTope();
	}

	public boolean tomarTopePilaDescarte(Jugador jugadorQueToma) {
		if (!this.esSuTurnoEnFase(jugadorQueToma, Fase.TOMAR))
			return false;
		if (this.pilaDescarte.getCantidadCartas() == 0)
			return false;

		jugadorQueToma.tomarCartaPilaDescarte(this.pilaDescarte);
		this.fase = Fase.DESCARTAR_O_CERRAR;
		return true;
	}

	public boolean tomarTopeMazo(Jugador jugadorQueToma) {
		if (!this.esSuTurnoEnFase(jugadorQueToma, Fase.TOMAR))
			return false;
		if (this.mazo.getCantidadCartas() == 0)
			this.mazo.reutilizarPilaDescarte(this.pilaDescarte);
		if (this.mazo.getCantidadCartas() == 0)
			return false;

		jugadorQueToma.tomarCartaMazo(this.mazo);
		this.fase = Fase.DESCARTAR_O_CERRAR;
		return true;
	}

	/**
	 * Descarta la carta en la posición indicada (empezando en 1) y pasa el
	 * turno al siguiente jugador.
	 */
	public boolean descartar(int cartaElegida, Jugador jugadorQueDescarta) {
		if (!this.esSuTurnoEnFase(jugadorQueDescarta, Fase.DESCARTAR_O_CERRAR))
			return false;
		if (cartaElegida < 1 || cartaElegida > jugadorQueDescarta.getMano().getCantidadCartas())
			return false;

		jugadorQueDescarta.descartarCarta(cartaElegida, this.pilaDescarte);
		this.siguienteTurno();
		return true;
	}

	/**
	 * Cierra la ronda: la carta de corte va a la pila de descarte y la ronda
	 * queda terminada. El turno no avanza, así que getJugadorActual sigue
	 * devolviendo a quien cerró.
	 */
	public boolean cerrarMano(Jugador jugadorQueCierra) {
		if (!this.esSuTurnoEnFase(jugadorQueCierra, Fase.DESCARTAR_O_CERRAR))
			return false;
		if (!jugadorQueCierra.getMano().esCerrable())
			return false;

		this.pilaDescarte.añadirCarta(jugadorQueCierra.getMano().cerrarMano());
		this.fase = Fase.TERMINADA;
		return true;
	}

	public void sumarPuntos(Jugador jugadorQueCerro) {
		for (Jugador jugador : this.jugadores) {
			jugador.sumarPuntosRonda(jugador == jugadorQueCerro);
		}
	}

}

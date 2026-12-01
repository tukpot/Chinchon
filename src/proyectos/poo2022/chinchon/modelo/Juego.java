package proyectos.poo2022.chinchon.modelo;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ar.edu.unlu.rmimvc.observer.ObservableRemoto;
import proyectos.poo2022.chinchon.enumerados.Evento;
import proyectos.poo2022.chinchon.interactuar.*;

public class Juego extends ObservableRemoto implements IJuego {
	private static final int PUNTOS_PARA_PERDER = 100;

	private Map<Integer, Jugador> jugadores = new LinkedHashMap<>();
	private Ronda ronda;

	public int conectarJugador(String nombre) {
		Jugador jugador = new Jugador(nombre);
		agregarJugador(jugador);
		System.out.println("Se conectó el jugador: " + jugador.getNombre() + " id:" + jugador.getId());
		return jugador.getId();
	}

	public Jugador[] getJugadores() {
		return jugadores.values().toArray(new Jugador[0]);
	}

	public void setListoParaJugar(int jugador, boolean estaListo) throws RemoteException {
		Jugador jugadorListo = this.getJugador(jugador);
		jugadorListo.setListoParaJugar(estaListo);
		if (estaListo)
			this.empezarAJugar();
	}

	public void tomarTopeMazo(int jugadorQueToma) throws RemoteException {
		Jugador jugador = this.getJugador(jugadorQueToma);
		if (this.ronda == null || jugador == null || !this.ronda.tomarTopeMazo(jugador))
			return;

		this.notificarObservadores(Evento.DESCARTAR_O_CERRAR);
	}

	public void tomarTopePilaDescarte(int jugadorQueToma) throws RemoteException {
		Jugador jugador = this.getJugador(jugadorQueToma);
		if (this.ronda == null || jugador == null || !this.ronda.tomarTopePilaDescarte(jugador))
			return;

		this.notificarObservadores(Evento.DESCARTAR_O_CERRAR);
	}

	public void descartar(int cartaElegida, int jugadorQueDescarta) throws RemoteException {
		Jugador jugador = this.getJugador(jugadorQueDescarta);
		if (this.ronda == null || jugador == null || !this.ronda.descartar(cartaElegida, jugador))
			return;

		this.notificarObservadores(Evento.NUEVO_TURNO);
	}

	private void nuevaRonda() throws RemoteException {
		for (Jugador jugador : this.jugadores.values()) {
			jugador.setListoParaJugar(false);
		}
		List<Jugador> listaJugadores = this.getJugadoresActivos();
		int numeroJugadorMano = (int) (Math.random() * listaJugadores.size());
		this.ronda = new Ronda(numeroJugadorMano, listaJugadores);
		this.notificarObservadores(Evento.NUEVO_TURNO);
	}

	public Jugador getJugadorActual() {
		if (this.ronda == null)
			return null;
		return this.ronda.getJugadorActual();
	}

	public Carta getTopePila() {
		if (this.ronda == null)
			return null;
		return this.ronda.getTopePila();
	}

	private void agregarJugador(Jugador jugador) {
		this.jugadores.put(jugador.getId(), jugador);
	}

	private boolean hayRondaEnCurso() {
		return this.ronda != null && !this.ronda.estaTerminada();
	}

	public void empezarAJugar() throws RemoteException {
		if (this.hayRondaEnCurso())
			return;

		List<Jugador> activos = this.getJugadoresActivos();
		if (activos.size() < 2) {
			System.out.println("no hay suficientes jugadores para empezar");
			return;
		}

		for (Jugador jugador : activos) {
			if (!jugador.getListoParaJugar()) {
				System.out.println("el jugador [" + jugador.getNombre() + "] aún no está listo");
				return;
			}
		}

		this.nuevaRonda();
	}

	private List<Jugador> getJugadoresActivos() {
		List<Jugador> activos = new ArrayList<>();
		for (Jugador jugador : this.jugadores.values()) {
			if (!jugador.estaEliminado())
				activos.add(jugador);
		}
		return activos;
	}

	private static EventoConPayload eventoDeJugador(Evento evento, Jugador jugador) {
		return new EventoConPayload(evento, jugador.getId(), jugador.getNombre());
	}

	private void notificar(List<Object> eventos) throws RemoteException {
		for (Object evento : eventos) {
			this.notificarObservadores(evento);
		}
	}

	public void terminarRonda(int idJugadorQueCierra) throws RemoteException {
		Jugador jugadorQueCierra = this.getJugador(idJugadorQueCierra);
		if (this.ronda == null || jugadorQueCierra == null || !this.ronda.cerrarMano(jugadorQueCierra))
			return;

		TopJugadores.getInstancia().agregarJugador(jugadorQueCierra);
		List<Object> eventos = new ArrayList<>();
		eventos.add(Evento.RONDA_TERMINADA);

		if (jugadorQueCierra.getMano().esChinchon()) {
			eventos.add(eventoDeJugador(Evento.GANASTE, jugadorQueCierra));
			this.notificar(eventos);
			return;
		}

		this.ronda.sumarPuntos(jugadorQueCierra);
		Jugador ganador = this.eliminarPerdedores(eventos);
		if (ganador != null)
			eventos.add(eventoDeJugador(Evento.GANASTE, ganador));
		this.notificar(eventos);
	}

	/**
	 * Elimina a los que jugaron la ronda y llegaron a PUNTOS_PARA_PERDER, y
	 * agrega un PERDISTE por cada uno. Si queda un solo jugador en pie, lo
	 * devuelve como ganador. Si llegaron todos a la vez, gana el que tenga
	 * menos puntos (ante igualdad, el primero en el orden de la ronda) y no se
	 * lo elimina. Devuelve null si la partida sigue.
	 */
	private Jugador eliminarPerdedores(List<Object> eventos) {
		List<Jugador> perdedores = new ArrayList<>();
		List<Jugador> enPie = new ArrayList<>();
		for (Jugador jugador : this.ronda.getJugadores()) {
			if (jugador.getPuntos() >= PUNTOS_PARA_PERDER)
				perdedores.add(jugador);
			else
				enPie.add(jugador);
		}

		Jugador ganador = null;
		if (enPie.size() == 1) {
			ganador = enPie.get(0);
		} else if (enPie.isEmpty()) {
			ganador = perdedores.get(0);
			for (Jugador perdedor : perdedores) {
				if (perdedor.getPuntos() < ganador.getPuntos())
					ganador = perdedor;
			}
			perdedores.remove(ganador);
		}

		for (Jugador perdedor : perdedores) {
			perdedor.setEliminado(true);
			eventos.add(eventoDeJugador(Evento.PERDISTE, perdedor));
		}
		return ganador;
	}

	/**
	 * Cantidad de jugadores que siguen en la partida (no eliminados).
	 */
	public int getCantidadJugadores() {
		return this.getJugadoresActivos().size();
	}

	public Jugador getJugador(int idJugador) {
		return this.jugadores.get(idJugador);
	}

	public void testearConectividad() throws RemoteException {
		System.out.println("mostrando mensaje en el servidor");
	}

	public String getJugadoresTopString() throws RemoteException {
		return TopJugadores.getInstancia().getJugadoresTopString();
	}
}

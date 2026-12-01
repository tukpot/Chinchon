package proyectos.poo2022.chinchon.modelo;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ar.edu.unlu.rmimvc.observer.ObservableRemoto;
import proyectos.poo2022.chinchon.enumerados.Evento;
import proyectos.poo2022.chinchon.interactuar.*;

/**
 * Modelo del juego que vive en el servidor.
 *
 * RMI atiende cada llamada en un hilo distinto, así que todo el estado se
 * accede con el lock tomado. Las notificaciones se mandan siempre después
 * de soltarlo: notificarObservadores es sincrónico y los clientes, dentro
 * del callback, vuelven a llamar a los getters desde otro hilo; si
 * notificáramos con el lock tomado se bloquearían para siempre.
 *
 * Los getters devuelven copias de los jugadores hechas con el lock tomado,
 * para que RMI no serialice un objeto que otro hilo está modificando.
 */
public class Juego extends ObservableRemoto implements IJuego {
	private static final int PUNTOS_PARA_PERDER = 100;

	private final Object lock = new Object();
	private final Map<Integer, Jugador> jugadores = new LinkedHashMap<>();
	private Ronda ronda;
	private boolean partidaEnCurso = false;

	public int conectarJugador(String nombre) {
		Jugador jugador;
		synchronized (this.lock) {
			jugador = new Jugador(nombre);
			this.jugadores.put(jugador.getId(), jugador);
		}
		System.out.println("Se conectó el jugador: " + jugador.getNombre() + " id:" + jugador.getId());
		return jugador.getId();
	}

	public Jugador[] getJugadores() {
		synchronized (this.lock) {
			Jugador[] copias = new Jugador[this.jugadores.size()];
			int i = 0;
			for (Jugador jugador : this.jugadores.values()) {
				copias[i++] = jugador.copiar();
			}
			return copias;
		}
	}

	public Jugador getJugador(int idJugador) {
		synchronized (this.lock) {
			return copiaDe(this.jugadores.get(idJugador));
		}
	}

	public Jugador getJugadorActual() {
		synchronized (this.lock) {
			if (this.ronda == null)
				return null;
			return copiaDe(this.ronda.getJugadorActual());
		}
	}

	public Carta getTopePila() {
		synchronized (this.lock) {
			if (this.ronda == null)
				return null;
			return this.ronda.getTopePila();
		}
	}

	/**
	 * Cantidad de jugadores que siguen en la partida (no eliminados).
	 */
	public int getCantidadJugadores() {
		synchronized (this.lock) {
			return this.getJugadoresActivos().size();
		}
	}

	public void setListoParaJugar(int idJugador, boolean estaListo) throws RemoteException {
		boolean empezoRonda = false;
		synchronized (this.lock) {
			Jugador jugador = this.jugadores.get(idJugador);
			if (jugador == null)
				return;
			jugador.setListoParaJugar(estaListo);
			if (estaListo)
				empezoRonda = this.intentarEmpezarRonda();
		}
		if (empezoRonda)
			this.notificarObservadores(Evento.NUEVO_TURNO);
	}

	public void empezarAJugar() throws RemoteException {
		boolean empezoRonda;
		synchronized (this.lock) {
			empezoRonda = this.intentarEmpezarRonda();
		}
		if (empezoRonda)
			this.notificarObservadores(Evento.NUEVO_TURNO);
	}

	public void tomarTopeMazo(int idJugador) throws RemoteException {
		synchronized (this.lock) {
			Jugador jugador = this.jugadores.get(idJugador);
			if (this.ronda == null || jugador == null || !this.ronda.tomarTopeMazo(jugador))
				return;
		}
		this.notificarObservadores(Evento.DESCARTAR_O_CERRAR);
	}

	public void tomarTopePilaDescarte(int idJugador) throws RemoteException {
		synchronized (this.lock) {
			Jugador jugador = this.jugadores.get(idJugador);
			if (this.ronda == null || jugador == null || !this.ronda.tomarTopePilaDescarte(jugador))
				return;
		}
		this.notificarObservadores(Evento.DESCARTAR_O_CERRAR);
	}

	public void descartar(int cartaElegida, int idJugador) throws RemoteException {
		synchronized (this.lock) {
			Jugador jugador = this.jugadores.get(idJugador);
			if (this.ronda == null || jugador == null || !this.ronda.descartar(cartaElegida, jugador))
				return;
		}
		this.notificarObservadores(Evento.NUEVO_TURNO);
	}

	public void terminarRonda(int idJugador) throws RemoteException {
		List<Object> eventos = new ArrayList<>();
		synchronized (this.lock) {
			Jugador jugadorQueCierra = this.jugadores.get(idJugador);
			if (this.ronda == null || jugadorQueCierra == null || !this.ronda.cerrarMano(jugadorQueCierra))
				return;

			TopJugadores.getInstancia().agregarJugador(jugadorQueCierra);
			eventos.add(Evento.RONDA_TERMINADA);

			if (jugadorQueCierra.getMano().esChinchon()) {
				this.partidaEnCurso = false;
				eventos.add(eventoDeJugador(Evento.GANASTE, jugadorQueCierra));
			} else {
				this.ronda.sumarPuntos(jugadorQueCierra);
				Jugador ganador = this.eliminarPerdedores(eventos);
				if (ganador != null) {
					this.partidaEnCurso = false;
					eventos.add(eventoDeJugador(Evento.GANASTE, ganador));
				}
			}
		}
		for (Object evento : eventos) {
			this.notificarObservadores(evento);
		}
	}

	public void testearConectividad() throws RemoteException {
		System.out.println("mostrando mensaje en el servidor");
	}

	public String getJugadoresTopString() throws RemoteException {
		return TopJugadores.getInstancia().getJugadoresTopString();
	}

	// Los métodos privados que siguen asumen que el lock ya está tomado.

	private static Jugador copiaDe(Jugador jugador) {
		return jugador == null ? null : jugador.copiar();
	}

	private static EventoConPayload eventoDeJugador(Evento evento, Jugador jugador) {
		return new EventoConPayload(evento, jugador.getId(), jugador.getNombre());
	}

	private List<Jugador> getJugadoresActivos() {
		List<Jugador> activos = new ArrayList<>();
		for (Jugador jugador : this.jugadores.values()) {
			if (!jugador.estaEliminado())
				activos.add(jugador);
		}
		return activos;
	}

	private boolean hayRondaEnCurso() {
		return this.ronda != null && !this.ronda.estaTerminada();
	}

	/**
	 * Arranca una ronda si no hay otra en curso y están listos todos los que
	 * van a jugarla: los activos si la partida sigue, o todos los conectados
	 * si hay que empezar una partida nueva. Devuelve true si arrancó.
	 */
	private boolean intentarEmpezarRonda() {
		if (this.hayRondaEnCurso())
			return false;

		List<Jugador> participantes = this.partidaEnCurso ? this.getJugadoresActivos()
				: new ArrayList<>(this.jugadores.values());
		if (participantes.size() < 2) {
			System.out.println("no hay suficientes jugadores para empezar");
			return false;
		}

		for (Jugador jugador : participantes) {
			if (!jugador.getListoParaJugar()) {
				System.out.println("el jugador [" + jugador.getNombre() + "] aún no está listo");
				return false;
			}
		}

		if (!this.partidaEnCurso)
			this.nuevaPartida();
		this.nuevaRonda();
		return true;
	}

	/**
	 * Deja a todos los conectados en cero y activos. Se hace recién al empezar
	 * la partida siguiente, no al declarar el ganador, para que mientras tanto
	 * las vistas puedan seguir mostrando los puntajes finales.
	 */
	private void nuevaPartida() {
		for (Jugador jugador : this.jugadores.values()) {
			jugador.reiniciarParaNuevaPartida();
		}
		this.partidaEnCurso = true;
	}

	private void nuevaRonda() {
		for (Jugador jugador : this.jugadores.values()) {
			jugador.setListoParaJugar(false);
		}
		List<Jugador> participantes = this.getJugadoresActivos();
		int jugadorMano = (int) (Math.random() * participantes.size());
		this.ronda = new Ronda(jugadorMano, participantes);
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
}

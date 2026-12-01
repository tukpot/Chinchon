package proyectos.poo2022.chinchon.interactuar;

import java.rmi.RemoteException;

import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import proyectos.poo2022.chinchon.enumerados.*;
import proyectos.poo2022.chinchon.modelo.Carta;
import proyectos.poo2022.chinchon.modelo.EventoConPayload;
import proyectos.poo2022.chinchon.modelo.Jugador;
import proyectos.poo2022.chinchon.vista.IVista;

public class Controlador implements IControladorRemoto {

	/** Valor de idJugador mientras el jugador no se conectó al servidor. */
	private static final int SIN_JUGADOR = -1;

	private IVista vista;
	private IJuego modelo;
	// se usan desde el EDT (inicio de sesión, botones) y desde los hilos de RMI (eventos)
	private volatile int idJugador = SIN_JUGADOR;
	private volatile boolean eliminado = false;

	@Override
	public void actualizar(IObservableRemoto arg0, Object arg1) throws RemoteException {
		if (!this.estaConectado()) {
			// todavía no inició sesión: los eventos no son para este cliente
			return;
		}


		if (arg1 instanceof EventoConPayload) {
			EventoConPayload eventoConPayload = (EventoConPayload) arg1;
			this.manejarEventoConPayload(eventoConPayload);
			return;
		}

		if (this.eliminado) {
			// un jugador eliminado ya no existe en el servidor: no hay mano que mostrar
			return;
		}

		if (arg1 instanceof Evento) {
			Evento evento = (Evento) arg1;
			this.manejarEventoSinPayload(evento);
		}
	}

	private void manejarEventoSinPayload(Evento evento) throws RemoteException {
		System.out.println("evento: " + evento + ", controlador del jugador " + this.idJugador);
		switch ((Evento) evento) {
			default:

				break;

			case ACTUALIZAR_CARTAS:
				vista.actualizarManoYPila();
				break;

			case DESCARTAR_O_CERRAR:
				if (this.esMiTurno()) {
					vista.descartarOCerrar();
				} else {
					vista.bloquear();
				}
				vista.actualizarManoYPila();
				break;

			case NUEVO_TURNO:
				if (this.esMiTurno()) {
					vista.tomarDeMazoOPila();
				} else {
					vista.bloquear();
				}
				vista.actualizarManoYPila();
				break;

			case RONDA_TERMINADA:
				// this.vista.actualizarPuntaje();
				this.vista.mostrarPuntos();
				this.vista.esperarNuevaRonda();
				// no se refrescan mano y pila: la ronda ya terminó
				break;
		}
	}

	private void manejarEventoConPayload(EventoConPayload eventoConPayload) throws RemoteException {
		Evento evento = eventoConPayload.getEvento();
		System.out.println("evento: " + evento + ", controlador del jugador " + this.idJugador);
		switch ((Evento) evento) {
			default:

				break;

			case GANASTE:
				int idGanador = eventoConPayload.getDatoNumerico();
				if (idGanador == this.idJugador) {
					vista.ganar();
				} else {
					vista.jugadorGano(this.getNombreDelEvento(eventoConPayload));
				}
				// el servidor reinicia la partida: todos, incluso los eliminados,
				// vuelven a esperar que los jugadores estén listos
				this.eliminado = false;
				vista.esperarNuevaPartida();
				return;

			case PERDISTE:
				int idPerdedor = eventoConPayload.getDatoNumerico();
				if (idPerdedor == this.idJugador) {
					this.eliminado = true;
					vista.perder();
				} else {
					vista.jugadorPerdio(this.getNombreDelEvento(eventoConPayload));
				}
				return;
		}

	}

	/**
	 * Nombre del jugador al que se refiere un evento de GANASTE o PERDISTE. El
	 * servidor puede mandarlo en el payload; si no, se lo pide por el id.
	 */
	private String getNombreDelEvento(EventoConPayload eventoConPayload) throws RemoteException {
		if (eventoConPayload.getObjetoPayload() instanceof String) {
			return (String) eventoConPayload.getObjetoPayload();
		}
		Jugador jugador = this.modelo.getJugador(eventoConPayload.getDatoNumerico());
		return jugador == null ? "Un jugador" : jugador.getNombre();
	}

	@Override
	public <T extends IObservableRemoto> void setModeloRemoto(T arg0) throws RemoteException {
		this.modelo = (IJuego) arg0;
	}

	public void setVista(IVista vista) {
		this.vista = vista;
	}

	/**
	 * Registra al jugador en el servidor.
	 *
	 * @throws RemoteException si no hay conexión con el servidor o falló la
	 *                         llamada; en ese caso el jugador sigue sin id.
	 */
	public void conectarJugador(String nombre) throws RemoteException {
		if (this.modelo == null) {
			throw new RemoteException("El cliente todavía no está conectado al servidor");
		}
		this.idJugador = this.modelo.conectarJugador(nombre);
	}

	public boolean estaConectado() {
		return this.idJugador != SIN_JUGADOR;
	}

	public Jugador getJugadorActual() throws RemoteException {
		return modelo.getJugadorActual();
	}

	public Carta getTopePila() throws RemoteException {
		return this.modelo.getTopePila();
	}

	public void tomarTopePilaDescarte() throws RemoteException {
		this.modelo.tomarTopePilaDescarte(this.idJugador);
	}

	public void tomarTopeMazo() throws RemoteException {
		this.modelo.tomarTopeMazo(this.idJugador);
	}

	public void descartar(int cartaElegida) throws RemoteException {
		this.modelo.descartar(cartaElegida, this.idJugador);
	}

	public Jugador[] getJugadores() throws RemoteException {
		return this.modelo.getJugadores();

	}

	public Jugador getJugador() throws RemoteException {
		return this.modelo.getJugador(idJugador);
	}

	public Jugador getJugador(int id) throws RemoteException {
		return this.modelo.getJugador(id);
	}

	public void setListoParaJugar(boolean listo) throws RemoteException {
		this.modelo.setListoParaJugar(this.idJugador, listo);
	}

	private boolean esMiTurno() throws RemoteException {
		Jugador jugadorActual = this.modelo.getJugadorActual();
		return jugadorActual != null && jugadorActual.getId() == this.idJugador;
	}

	public void terminarRonda() throws RemoteException {
		this.modelo.terminarRonda(this.idJugador);

	}

	public int getCantidadJugadores() throws RemoteException {
		return this.modelo.getCantidadJugadores();
	}

	public void testConectado() throws RemoteException {
		this.modelo.testearConectividad();
	}

	public String getJugadoresTopString() throws RemoteException {
		return this.modelo.getJugadoresTopString();
	}
}

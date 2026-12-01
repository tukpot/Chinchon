package proyectos.poo2022.chinchon.modelo;

import java.io.*;
import java.util.*;

public class TopJugadores {
	private static TopJugadores instancia;

	private List<JugadorTop> listaJugadoresTop;
	private final String nombreArchivoTopJugadores = "top_jugadores.ser";
	private final int cantidadMaximaTop = 10;

	private TopJugadores() {
		this.listaJugadoresTop = this.cargarJugadoresDesdeArchivo();
	}

	public static synchronized TopJugadores getInstancia() {
		if (instancia == null) {
			instancia = new TopJugadores();
		}
		return instancia;
	}

	public synchronized void agregarJugador(Jugador jugadorNuevo) {
		for (JugadorTop jugadorTop : this.listaJugadoresTop) {
			if (jugadorTop.getNombre().equalsIgnoreCase(jugadorNuevo.getNombre())) {
				jugadorTop.aumentarRondasGanadas();
				this.ordenarYLimitarLista();
				this.guardarJugadoresEnArchivo();
				return;
			}
		}

		JugadorTop nuevoJugadorTop = new JugadorTop(jugadorNuevo.getNombre(), 1);
		this.listaJugadoresTop.add(nuevoJugadorTop);
		this.ordenarYLimitarLista();
		this.guardarJugadoresEnArchivo();
	}

	public synchronized List<JugadorTop> getJugadoresTop() {
		return new ArrayList<>(this.listaJugadoresTop);
	}

	private void ordenarYLimitarLista() {
		this.listaJugadoresTop.sort((a, b) -> Integer.compare(b.getRondasGanadas(), a.getRondasGanadas()));
		if (this.listaJugadoresTop.size() > this.cantidadMaximaTop) {
			this.listaJugadoresTop = new ArrayList<>(this.listaJugadoresTop.subList(0, this.cantidadMaximaTop));
		}
	}

	private void guardarJugadoresEnArchivo() {
		try (ObjectOutputStream flujoSalida = new ObjectOutputStream(
				new FileOutputStream(this.nombreArchivoTopJugadores))) {
			flujoSalida.writeObject(this.listaJugadoresTop);
		} catch (IOException excepcion) {
			excepcion.printStackTrace();
		}
	}

	private List<JugadorTop> cargarJugadoresDesdeArchivo() {
		File archivo = new File(this.nombreArchivoTopJugadores);
		if (!archivo.exists())
			return new ArrayList<>();

		try (ObjectInputStream flujoEntrada = new ObjectInputStream(
				new FileInputStream(this.nombreArchivoTopJugadores))) {
			Object leido = flujoEntrada.readObject();
			List<JugadorTop> jugadoresTop = new ArrayList<>();
			if (leido instanceof List<?>) {
				for (Object elemento : (List<?>) leido) {
					if (elemento instanceof JugadorTop)
						jugadoresTop.add((JugadorTop) elemento);
				}
			}
			return jugadoresTop;
		} catch (IOException | ClassNotFoundException excepcion) {
			excepcion.printStackTrace();
			return new ArrayList<>();
		}
	}

	public synchronized String getJugadoresTopString() {
		return formatearJugadoresTop(this.getJugadoresTop());
	}

	private static String formatearJugadoresTop(List<JugadorTop> jugadoresTop) {
		StringBuilder resultado = new StringBuilder();
		int posicion = 1;

		for (JugadorTop jugador : jugadoresTop) {
			resultado.append(posicion++)
					.append(". ")
					.append(jugador.getNombre())
					.append(" - ")
					.append(jugador.getRondasGanadas())
					.append(" rondas ganadas\n");
		}
		if (resultado.toString().length() < 1)
			return "Todavía nadie ganó una ronda.";
		return resultado.toString();
	}

}

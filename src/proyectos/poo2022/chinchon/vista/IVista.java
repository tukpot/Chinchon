package proyectos.poo2022.chinchon.vista;

import java.rmi.RemoteException;

import proyectos.poo2022.chinchon.interactuar.Controlador;

public interface IVista {

	void iniciar();

	void bloquear() throws RemoteException;

	void actualizarManoYPila() throws RemoteException;

	void tomarDeMazoOPila() throws RemoteException;

	void descartarOCerrar() throws RemoteException;

	void mostrarPuntos() throws RemoteException;

	void perder() throws RemoteException;

    void ganar() throws RemoteException;

	/** Avisa que otro jugador ganó la partida. */
	void jugadorGano(String nombre) throws RemoteException;

	/** Avisa que otro jugador llegó a 100 puntos y quedó fuera. */
	void jugadorPerdio(String nombre) throws RemoteException;

	void esperarNuevaRonda() throws RemoteException;

	/** Terminó la partida: hay que volver a confirmar "listo" para jugar otra. */
	void esperarNuevaPartida() throws RemoteException;

}

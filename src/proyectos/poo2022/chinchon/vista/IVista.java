package proyectos.poo2022.chinchon.vista;

import java.rmi.RemoteException;

import proyectos.poo2022.chinchon.interactuar.Controlador;

/**
 * Lo que el controlador le pide a una vista.
 *
 * Salvo iniciar(), estos métodos los llama el Controlador desde hilos de RMI,
 * mientras el servidor espera (la notificación es sincrónica, y puede haberla
 * disparado un botón de esta misma vista que está bloqueando el EDT). Por eso
 * las implementaciones hacen las lecturas remotas en el hilo que las llama y
 * después actualizan Swing con SwingUtilities.invokeLater, nunca con
 * invokeAndWait.
 */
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

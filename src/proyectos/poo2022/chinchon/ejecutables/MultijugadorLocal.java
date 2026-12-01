package proyectos.poo2022.chinchon.ejecutables;

import java.rmi.RemoteException;

import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import ar.edu.unlu.rmimvc.servidor.Servidor;
import proyectos.poo2022.chinchon.interactuar.Controlador;
import proyectos.poo2022.chinchon.modelo.Juego;
import proyectos.poo2022.chinchon.vista.IVista;
import proyectos.poo2022.chinchon.vista.pseudoconsola.PseudoConsola;
import proyectos.poo2022.chinchon.vista.vista2D.Vista2D;

/**
 * Levanta el servidor y varios clientes en un mismo proceso, todo sobre
 * 127.0.0.1. Cada cliente usa su propio puerto RMI (9999, 9998, ...).
 *
 * Argumentos: el tipo de vista de cada cliente ("2d" o "consola").
 * Sin argumentos abre dos clientes con Vista2D.
 * Ej: MultijugadorLocal 2d consola 2d
 */
public class MultijugadorLocal {

	private static final String HOST = "127.0.0.1";
	private static final int PUERTO_SERVIDOR = 8888;
	private static final int PUERTO_PRIMER_CLIENTE = 9999;

	public static void main(String[] args) throws RemoteException, RMIMVCException {
		String[] vistas = args.length > 0 ? args : new String[] { "2d", "2d" };

		System.setProperty("java.rmi.server.hostname", HOST);

		Servidor servidor = new Servidor(HOST, PUERTO_SERVIDOR);
		servidor.iniciar(new Juego());
		System.out.println("Servidor RMI corriendo en: " + HOST + ":" + PUERTO_SERVIDOR);

		for (int i = 0; i < vistas.length; i++) {
			Controlador controlador = new Controlador();
			IVista vista = crearVista(vistas[i], controlador);
			Cliente cliente = new Cliente(HOST, PUERTO_PRIMER_CLIENTE - i, HOST, PUERTO_SERVIDOR);
			vista.iniciar();
			cliente.iniciar(controlador);
		}
	}

	private static IVista crearVista(String tipo, Controlador controlador) {
		switch (tipo.toLowerCase()) {
			case "2d":
				return new Vista2D(controlador);
			case "consola":
				return new PseudoConsola(controlador);
			default:
				throw new IllegalArgumentException("Vista desconocida: " + tipo + " (usar \"2d\" o \"consola\")");
		}
	}
}

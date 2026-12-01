package proyectos.poo2022.chinchon.ejecutables;

import java.rmi.RemoteException;

import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.servidor.Servidor;
import proyectos.poo2022.chinchon.modelo.Juego;

public class ServidorJuego {

	public static void main(String[] args) {
		String ipLocal = Red.obtenerIPLocal();
		if (ipLocal == null) {
			System.err.println("No se pudo determinar la IP local. Abortando.");
			return;
		}

		// Escucha en todas las interfaces, pero los stubs que reciben los clientes
		// apuntan a la IP local
		System.setProperty("java.rmi.server.hostname", ipLocal);
		Servidor servidor = new Servidor("0.0.0.0", Red.PUERTO_SERVIDOR);

		try {
			servidor.iniciar(new Juego());
			System.out.println("Servidor RMI corriendo en: " + ipLocal + ":" + Red.PUERTO_SERVIDOR);
		} catch (RemoteException | RMIMVCException e) {
			e.printStackTrace();
		}
	}
}

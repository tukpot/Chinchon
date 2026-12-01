package proyectos.poo2022.chinchon.ejecutables;

import java.rmi.RemoteException;
import java.util.function.Function;

import javax.swing.JOptionPane;

import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import proyectos.poo2022.chinchon.interactuar.Controlador;
import proyectos.poo2022.chinchon.vista.IVista;

/**
 * Pasos comunes para conectar un cliente a un servidor remoto: pregunta el
 * puerto del cliente y la IP del servidor, crea la vista y arranca el cliente
 * RMI.
 */
final class IniciadorCliente {

	private IniciadorCliente() {
	}

	static void iniciar(Function<Controlador, IVista> crearVista) {
		String ipCliente = Red.obtenerIPLocal();
		if (ipCliente == null) {
			System.err.println("No se pudo determinar la IP local del cliente. Abortando.");
			return;
		}

		String puerto = (String) JOptionPane.showInputDialog(
				null,
				"Seleccione el puerto en el que escuchará peticiones el cliente",
				"Puerto del cliente",
				JOptionPane.QUESTION_MESSAGE,
				null,
				null,
				Red.PUERTO_CLIENTE);

		String ipServidor = (String) JOptionPane.showInputDialog(
				null,
				"Seleccione la IP en la que corre el servidor (si está corriendo en su misma PC, deje el default)",
				"IP del servidor",
				JOptionPane.QUESTION_MESSAGE,
				null,
				null,
				Red.HOST_LOCAL);

		// El servidor le habla al cliente por callbacks: tiene que poder llegar a esta IP
		System.setProperty("java.rmi.server.hostname", ipCliente);

		Controlador controlador = new Controlador();
		IVista vista = crearVista.apply(controlador);
		Cliente cliente = new Cliente(ipCliente, Integer.parseInt(puerto), ipServidor, Red.PUERTO_SERVIDOR);
		vista.iniciar();

		try {
			cliente.iniciar(controlador);
		} catch (RemoteException | RMIMVCException e) {
			e.printStackTrace();
		}
	}
}

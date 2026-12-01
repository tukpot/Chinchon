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
		Integer puerto = pedirPuerto();
		if (puerto == null)
			System.exit(0);

		String ipServidor = pedirIPServidor();
		if (ipServidor == null)
			System.exit(0);

		// El servidor le habla al cliente por callbacks: tiene que poder llegar a esta IP
		String ipCliente = Red.obtenerIPLocal();
		System.setProperty("java.rmi.server.hostname", ipCliente);

		Controlador controlador = new Controlador();
		IVista vista = crearVista.apply(controlador);
		Cliente cliente = new Cliente(ipCliente, puerto, ipServidor, Red.PUERTO_SERVIDOR);
		vista.iniciar();

		try {
			cliente.iniciar(controlador);
		} catch (RemoteException | RMIMVCException e) {
			// p. ej. el puerto del cliente ya está en uso o el servidor no responde
			e.printStackTrace();
			JOptionPane.showMessageDialog(null,
					"No se pudo conectar con el servidor " + ipServidor + ":" + Red.PUERTO_SERVIDOR
							+ " escuchando en el puerto " + puerto + ".\n" + e.getMessage(),
					"Error de conexión", JOptionPane.ERROR_MESSAGE);
			System.exit(1);
		}
	}

	/** Devuelve null si el usuario cancela. */
	private static Integer pedirPuerto() {
		Object valorInicial = Red.PUERTO_CLIENTE;
		while (true) {
			String texto = (String) JOptionPane.showInputDialog(
					null,
					"Seleccione el puerto en el que escuchará peticiones el cliente",
					"Puerto del cliente",
					JOptionPane.QUESTION_MESSAGE,
					null,
					null,
					valorInicial);
			if (texto == null)
				return null;

			try {
				int puerto = Integer.parseInt(texto.trim());
				if (puerto >= 1 && puerto <= 65535)
					return puerto;
			} catch (NumberFormatException e) {
				// se informa abajo
			}
			JOptionPane.showMessageDialog(null, "\"" + texto + "\" no es un puerto válido (tiene que ser un número entre 1 y 65535).",
					"Puerto inválido", JOptionPane.ERROR_MESSAGE);
			valorInicial = texto;
		}
	}

	/** Devuelve null si el usuario cancela. */
	private static String pedirIPServidor() {
		while (true) {
			String ip = (String) JOptionPane.showInputDialog(
					null,
					"Seleccione la IP en la que corre el servidor (si está corriendo en su misma PC, deje el default)",
					"IP del servidor",
					JOptionPane.QUESTION_MESSAGE,
					null,
					null,
					Red.HOST_LOCAL);
			if (ip == null)
				return null;
			if (!ip.isBlank())
				return ip.trim();
			JOptionPane.showMessageDialog(null, "Hay que ingresar la IP del servidor.", "IP vacía",
					JOptionPane.ERROR_MESSAGE);
		}
	}
}

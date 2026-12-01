package proyectos.poo2022.chinchon.ejecutables;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

/**
 * Constantes y utilidades de red compartidas por los ejecutables.
 */
final class Red {

	static final String HOST_LOCAL = "127.0.0.1";
	static final int PUERTO_SERVIDOR = 8888;
	/** Puerto del primer cliente; los siguientes usan 9998, 9997, ... */
	static final int PUERTO_CLIENTE = 9999;

	private Red() {
	}

	/**
	 * Devuelve la primera IPv4 de una interfaz activa que no sea loopback, o null
	 * si no hay ninguna.
	 */
	static String obtenerIPLocal() {
		try {
			Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
			while (interfaces.hasMoreElements()) {
				NetworkInterface ni = interfaces.nextElement();
				if (!ni.isUp() || ni.isLoopback() || ni.isVirtual())
					continue;

				Enumeration<InetAddress> direcciones = ni.getInetAddresses();
				while (direcciones.hasMoreElements()) {
					InetAddress direccion = direcciones.nextElement();
					if (direccion instanceof Inet4Address && !direccion.isLoopbackAddress()) {
						return direccion.getHostAddress();
					}
				}
			}
		} catch (SocketException e) {
			e.printStackTrace();
		}
		return null;
	}
}

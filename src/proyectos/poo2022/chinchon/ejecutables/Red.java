package proyectos.poo2022.chinchon.ejecutables;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Collections;
import java.util.List;

/**
 * Constantes y utilidades de red compartidas por los ejecutables.
 */
final class Red {

	static final String HOST_LOCAL = "127.0.0.1";
	static final int PUERTO_SERVIDOR = 8888;
	/** Puerto del primer cliente; los siguientes usan 9998, 9997, ... */
	static final int PUERTO_CLIENTE = 9999;

	/**
	 * Prefijos de interfaces que no sirven para que otra PC de la LAN nos
	 * encuentre: Docker, bridges y máquinas virtuales, y VPNs.
	 */
	private static final List<String> PREFIJOS_IGNORADOS = List.of(
			"docker", "br-", "veth", "virbr", "vmnet", "vboxnet", "lxc", "lxd", "podman", "cni", "flannel",
			"tun", "tap", "wg", "tailscale", "zt", "utun", "ppp");

	private Red() {
	}

	/**
	 * Busca la IPv4 con la que esta PC es alcanzable desde la LAN. Prefiere las
	 * direcciones privadas (192.168.x.x, 10.x.x.x, 172.16-31.x.x) y saltea las
	 * interfaces virtuales. Si no encuentra ninguna, devuelve 127.0.0.1 para que
	 * igual se pueda jugar en la misma PC.
	 */
	static String obtenerIPLocal() {
		String otraDireccion = null;
		try {
			for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
				if (!ni.isUp() || ni.isLoopback() || ni.isVirtual() || esIgnorada(ni.getName()))
					continue;

				for (InetAddress direccion : Collections.list(ni.getInetAddresses())) {
					if (!(direccion instanceof Inet4Address) || direccion.isLoopbackAddress()
							|| direccion.isLinkLocalAddress())
						continue;
					if (direccion.isSiteLocalAddress())
						return direccion.getHostAddress();
					if (otraDireccion == null)
						otraDireccion = direccion.getHostAddress();
				}
			}
		} catch (SocketException e) {
			System.err.println("No se pudieron listar las interfaces de red: " + e.getMessage());
		}

		if (otraDireccion != null)
			return otraDireccion;
		System.err.println("No se encontró una IP de red, se usa " + HOST_LOCAL + " (solo se puede jugar en esta PC).");
		return HOST_LOCAL;
	}

	private static boolean esIgnorada(String nombreInterfaz) {
		String nombre = nombreInterfaz.toLowerCase();
		return PREFIJOS_IGNORADOS.stream().anyMatch(nombre::startsWith);
	}
}

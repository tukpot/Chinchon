package proyectos.poo2022.chinchon.ejecutables;

import proyectos.poo2022.chinchon.vista.pseudoconsola.PseudoConsola;

public class ConectarClienteConsola {

	public static void main(String[] args) {
		IniciadorCliente.iniciar(PseudoConsola::new);
	}
}

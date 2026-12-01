package proyectos.poo2022.chinchon.ejecutables;

import proyectos.poo2022.chinchon.vista.vista2D.Vista2D;

public class ConectarClienteGrafico {

	public static void main(String[] args) {
		IniciadorCliente.iniciar(Vista2D::new);
	}
}

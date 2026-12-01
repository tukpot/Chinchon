package proyectos.poo2022.chinchon.utilidades;

public abstract class MetodosUtiles {

	public static boolean esInt(String text) {
		try {
			Integer.valueOf(text);
		} catch (Exception e) {
			return false;
		}
		return true;
	}

}

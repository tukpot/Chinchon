package proyectos.poo2022.chinchon.vista.common;

import java.rmi.RemoteException;

import javax.swing.JFrame;

import proyectos.poo2022.chinchon.interactuar.Controlador;
import proyectos.poo2022.chinchon.modelo.Carta;
import proyectos.poo2022.chinchon.modelo.Jugador;
import proyectos.poo2022.chinchon.modelo.Mano;
import proyectos.poo2022.chinchon.vista.IVista;

public abstract class VistaBase extends JFrame implements IVista {

    private VentanaInicioSesion vInicioSesion;
    private Controlador controlador;

    public abstract void logicaInicioAdicional();

    public abstract void sesionIniciada(String nombreJugador) throws RemoteException;

    /** Muestra un mensaje de error al usuario. Puede llamarse desde cualquier hilo. */
    protected abstract void mostrarError(String mensaje);

    /** Una acción que habla con el servidor y puede fallar por la red. */
    @FunctionalInterface
    protected interface AccionRemota {
        void ejecutar() throws RemoteException;
    }

    /**
     * Ejecuta una acción remota (típicamente en respuesta a un botón) y, si falla
     * la comunicación con el servidor, se lo avisa al usuario en vez de perder
     * el error en la consola.
     */
    protected final void ejecutarAccionRemota(AccionRemota accion) {
        try {
            accion.ejecutar();
        } catch (RemoteException e) {
            e.printStackTrace();
            this.mostrarError("Falló la comunicación con el servidor. Probá de nuevo.");
        }
    }

    public VistaBase(Controlador controlador) {
        super();
        this.vInicioSesion = new VentanaInicioSesion();
        this.controlador = controlador;
        this.controlador.setVista(this);

        this.vInicioSesion.onClickIniciar(e -> this.iniciarSesion());
    }

    private void iniciarSesion() {
        if (this.controlador.estaConectado()) {
            return; // por si se apretó "Iniciar" dos veces seguidas
        }
        String nombre = this.vInicioSesion.getGetNombreUsuario();
        try {
            this.controlador.conectarJugador(nombre);
        } catch (RemoteException e) {
            e.printStackTrace();
            // la ventana de inicio de sesión queda abierta para reintentar
            this.vInicioSesion.mostrarError("No se pudo conectar con el servidor. "
                    + "Revisá que esté corriendo y volvé a intentar.");
            return;
        }
        this.vInicioSesion.setVisible(false);
        this.ejecutarAccionRemota(() -> this.sesionIniciada(nombre));
    }

    public final void iniciar() {
        // Patrón Template
        this.mostrarInicioSesion();
        this.logicaInicioAdicional();
    }

    private final void mostrarInicioSesion() {
        this.vInicioSesion.setVisible(true);
    }

    public final void setListoParaJugar(boolean listo) throws RemoteException {
        this.controlador.setListoParaJugar(listo);
    }

    public final Carta getTopePila() throws RemoteException {
        return this.controlador.getTopePila();
    }

    /** Devuelve la mano del jugador, o null si ya no existe en el servidor. */
    public final Mano getMano() throws RemoteException {
        Jugador jugador = this.controlador.getJugador();
        return jugador == null ? null : jugador.getMano();
    }

    public final void tomarTopeMazo() throws RemoteException {
        this.controlador.tomarTopeMazo();
    }

    public final void terminarRonda() throws RemoteException {
        this.controlador.terminarRonda();
    }

    public final void tomarTopePilaDescarte() throws RemoteException {
        this.controlador.tomarTopePilaDescarte();
    }

    public final void descartar(int cartaElegida) throws RemoteException {
        this.controlador.descartar(cartaElegida);
    }

    public final Jugador getJugadorActual() throws RemoteException {
        return this.controlador.getJugadorActual();
    }

    /** Nombre del jugador que tiene el turno (puede no haber uno si la ronda no empezó). */
    public final String getNombreJugadorActual() throws RemoteException {
        Jugador jugadorActual = this.getJugadorActual();
        return jugadorActual == null ? "otro jugador" : jugadorActual.getNombre();
    }

    public final Jugador[] getJugadores() throws RemoteException {
        return this.controlador.getJugadores();
    }

    public final Jugador getJugador(int id) throws RemoteException {
        return this.controlador.getJugador(id);
    }

    public final Jugador getJugador() throws RemoteException {
        return this.controlador.getJugador();
    }

    public final int getCantidadJugadores() throws RemoteException {
        return this.controlador.getCantidadJugadores();
    }

    public final void testConectado() throws RemoteException {
        this.controlador.testConectado();
    }

    public final String getJugadoresTopString() throws RemoteException {
        return this.controlador.getJugadoresTopString();
    }
}

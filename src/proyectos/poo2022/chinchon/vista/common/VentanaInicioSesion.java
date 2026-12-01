package proyectos.poo2022.chinchon.vista.common;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import net.miginfocom.swing.MigLayout;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import java.awt.event.ActionListener;

import proyectos.poo2022.chinchon.modelo.Jugador;

public class VentanaInicioSesion extends JFrame {

    private JPanel contentPane;
    private JTextField textUsuario;
    private JButton btnIniciar;

    /**
     * Create the frame.
     */
    public VentanaInicioSesion() {
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 340, 109);
        setLocationRelativeTo(null);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(new MigLayout("", "[][grow]", "[][]"));

        JLabel lblUsuario = new JLabel("Usuario");
        contentPane.add(lblUsuario, "cell 0 0,alignx trailing");

        // se propone un nombre aleatorio, seleccionado para poder escribir encima
        textUsuario = new JTextField(Jugador.generarNombreAleatorio());
        textUsuario.selectAll();
        contentPane.add(textUsuario, "cell 1 0,growx");
        textUsuario.setColumns(10);

        btnIniciar = new JButton("Iniciar");
        contentPane.add(btnIniciar, "cell 1 1,alignx right");

        SwingUtilities.getRootPane(btnIniciar).setDefaultButton(btnIniciar);
    }

    public void onClickIniciar(ActionListener listener) {
        this.btnIniciar.addActionListener(listener);
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error de conexión", JOptionPane.ERROR_MESSAGE);
    }

    /** Nombre ingresado; si quedó vacío, uno aleatorio. */
    public String getNombreUsuario() {
        String nombre = this.textUsuario.getText().trim();
        return Jugador.validarNombre(nombre) ? nombre : Jugador.generarNombreAleatorio();
    }
}

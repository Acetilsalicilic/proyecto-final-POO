package ui.gui;

import entidades.personas.Persona;
import entidades.personas.empleados.Administrador;
import entidades.personas.empleados.Entrenador;
import ui.gui.admin.VistaAdmin;
import ui.gui.entrenador.VistaEntrenador;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class GUI {
    public static final Font FUENTE_TITULO = new Font("Adwaita Sans", Font.PLAIN, 30);

    private static final String LOGIN = "login";
    private static final String VISTA_ADMIN = "vistaAdmin";
    private static final String VISTA_ENTRENADOR = "vistaEntrenador";

    private JFrame frame;
    private JPanel main = new JPanel();
    private JPanel vistaActual;

    public GUI() {
        frame = new JFrame("Sistema GYM");
        main.setLayout(new CardLayout());
        frame.add(main);

        var mgr = (CardLayout) main.getLayout();
        Runnable volverAlLogin = () -> mgr.show(main, LOGIN);

        Consumer<Persona> enExito = persona -> {
            switch (persona) {
                case Administrador adm -> mostrarVista(
                        new VistaAdmin(adm, volverAlLogin), VISTA_ADMIN, mgr);
                case Entrenador ent -> mostrarVista(
                        new VistaEntrenador(ent, volverAlLogin), VISTA_ENTRENADOR, mgr);
                default -> JOptionPane.showMessageDialog(frame, "Error: no existe una vista para el tipo de usuario");
            }
        };

        // Las credenciales incorrectas se muestran dentro del panel; este callback
        // sólo cubre errores inesperados al verificar.
        main.add(new Login(enExito,
                () -> JOptionPane.showMessageDialog(frame, "No se pudo completar el ingreso")),
                LOGIN);

        // Configurar la ventana
        frame.setBounds(200, 200, 800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
    /** Sustituye la vista anterior para no acumular cartas al repetir login. */
    private void mostrarVista(JPanel vista, String nombre, CardLayout mgr) {
        if (vistaActual != null)
            main.remove(vistaActual);
        vistaActual = vista;
        main.add(vista, nombre);
        mgr.show(main, nombre);
    }

    public void show() {
        frame.setVisible(true);
    }
}

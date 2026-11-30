package ui.gui.admin;

import Espacios.Disponibilidad;
import Espacios.Espacio;
import Espacios.SaunaIndividual;
import entidades.actividades.Clase;
import entidades.sistema.RegistroLogin;
import servicios.ISuscriptor;
import servicios.ServicioClientes;
import servicios.ServicioClase;
import servicios.ServicioEmpleados;
import servicios.ServicioEspacios;
import servicios.ServicioHistorialLogins;
import servicios.ServicioUsuarios;
import ui.gui.GUI;
import ui.gui.componentes.Pantalla;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Panel de inicio del administrador: resumen, accesos rápidos y actividad reciente. */
public class PantallaInicioAdmin extends Pantalla implements ISuscriptor {
    public record Acciones(Runnable clientes, Runnable registrarCliente, Runnable empleados,
                           Runnable registrarEmpleado, Runnable registrarUsuario,
                           Runnable registrarSauna, Runnable editarEspacio, Runnable historial) {
    }

    private static final DateTimeFormatter FECHA_LARGA =
            DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-ES"));
    private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final String nombre;
    private final Acciones acciones;
    private final JPanel tarjetas = new JPanel(new GridLayout(0, 3, 10, 10));
    private final JPanel actividad = new JPanel();

    public PantallaInicioAdmin(String nombre, Acciones acciones) {
        this.nombre = nombre;
        this.acciones = acciones;

        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        actividad.setLayout(new BoxLayout(actividad, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Bienvenido, " + nombre);
        titulo.setFont(GUI.FUENTE_TITULO);
        anadir(titulo);
        anadir(new JLabel(LocalDate.now().format(FECHA_LARGA)));
        anadir(Box.createVerticalStrut(14));

        anadir(seccion("Resumen"));
        anadir(tarjetas);
        anadir(Box.createVerticalStrut(14));

        anadir(seccion("Accesos rápidos"));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        botones.add(boton("Clientes", acciones.clientes()));
        botones.add(boton("Registrar cliente", acciones.registrarCliente()));
        botones.add(boton("Empleados", acciones.empleados()));
        botones.add(boton("Registrar empleado", acciones.registrarEmpleado()));
        botones.add(boton("Crear usuario", acciones.registrarUsuario()));
        botones.add(boton("Registrar sauna individual", acciones.registrarSauna()));
        botones.add(boton("Editar espacios", acciones.editarEspacio()));
        botones.add(boton("Ver historial", acciones.historial()));
        botones.add(boton("Actualizar", this::actualizar));
        anadir(botones);
        anadir(Box.createVerticalStrut(14));

        anadir(seccion("Actividad reciente"));
        anadir(actividad);

        ServicioClientes.instancia().suscribir(this);
        ServicioEmpleados.getInstance().suscribir(this);
        ServicioClase.instancia().suscribir(this);
        ServicioEspacios.instancia().suscribir(this);
        ServicioHistorialLogins.instancia().suscribir(this);

        actualizar();
    }

    private void actualizar() {
        tarjetas.removeAll();
        tarjetas.add(tarjeta("Clientes", String.valueOf(ServicioClientes.instancia().getTodos().size())));
        tarjetas.add(tarjeta("Empleados", String.valueOf(ServicioEmpleados.getInstance().getTodos().size())));
        tarjetas.add(tarjeta("Clases", String.valueOf(ServicioClase.instancia().getTodos().size())));

        List<Espacio> espacios = ServicioEspacios.instancia().getTodos();
        long disponibles = espacios.stream().filter(e -> e.getEstado() == Disponibilidad.DISPONIBLE).count();
        long saunasLibres = espacios.stream()
                .filter(e -> e instanceof SaunaIndividual)
                .filter(e -> e.getEstado() == Disponibilidad.DISPONIBLE)
                .filter(e -> e.getPersonasPresentes().isEmpty())
                .count();
        tarjetas.add(tarjeta("Espacios disponibles", disponibles + " / " + espacios.size()));
        tarjetas.add(tarjeta("Saunas individuales libres", String.valueOf(saunasLibres)));
        tarjetas.add(tarjeta("Usuarios registrados",
                String.valueOf(ServicioUsuarios.instancia().getTodos().size())));
        ajustarAltura(tarjetas);

        actividad.removeAll();
        List<RegistroLogin> accesos = ServicioHistorialLogins.instancia().getTodos();
        if (accesos.isEmpty()) {
            actividad.add(linea("Todavía no hay inicios de sesión registrados"));
        } else {
            actividad.add(linea("Últimos accesos:"));
            for (int i = accesos.size() - 1; i >= Math.max(0, accesos.size() - 4); i--) {
                RegistroLogin r = accesos.get(i);
                actividad.add(linea("• " + r.getFechaHora().format(FECHA_CORTA) + " · " + r.getNombreUsuario()
                        + " · " + (r.isExitoso() ? "Correcto" : "Fallido")));
            }
        }

        List<Clase> casiLlenas = ServicioClase.instancia().getTodos().stream()
                .filter(c -> c.getCupoDisponible() > 0 && c.getCupoDisponible() <= 2)
                .limit(3).toList();
        if (!casiLlenas.isEmpty()) {
            actividad.add(Box.createVerticalStrut(6));
            actividad.add(linea("Clases con poco cupo:"));
            for (Clase c : casiLlenas)
                actividad.add(linea("• " + c.getNombre() + " ["
                        + (c.getFecha() != null ? c.getFecha() : "Sin fecha") + "] "
                        + c.getHoraInicio() + ": " + c.getCupoDisponible() + " lugar(es)"));
        }
        ajustarAltura(actividad);

        revalidate();
        repaint();
    }

    @Override
    public void notificar() {
        SwingUtilities.invokeLater(this::actualizar);
    }

    private void anadir(Component c) {
        if (c instanceof JComponent jc) {
            jc.setAlignmentX(Component.LEFT_ALIGNMENT);
            addComponente(jc);
        } else {
            contenedor.add(c);
        }
    }

    private JLabel seccion(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(GUI.FUENTE_TITULO.deriveFont(Font.BOLD, 16f));
        return l;
    }

    private JPanel tarjeta(String titulo, String valor) {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 210)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JLabel t = new JLabel(titulo);
        t.setFont(new Font("Adwaita Sans", Font.PLAIN, 12));
        JLabel v = new JLabel(valor);
        v.setFont(GUI.FUENTE_TITULO.deriveFont(Font.BOLD, 20f));

        p.add(t, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    private JPanel linea(String texto) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        p.add(new JLabel(texto));
        return p;
    }

    private JButton boton(String texto, Runnable accion) {
        JButton b = new JButton(texto);
        b.addActionListener(_ -> accion.run());
        return b;
    }

    private void ajustarAltura(JPanel p) {
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height + 1));
    }
}

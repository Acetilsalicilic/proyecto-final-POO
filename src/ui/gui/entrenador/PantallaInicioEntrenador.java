package ui.gui.entrenador;

import entidades.actividades.Clase;
import entidades.actividades.TipoClase;
import entidades.personas.empleados.Entrenador;
import servicios.ISuscriptor;
import servicios.ServicioClase;
import servicios.ServicioEntrenador;
import ui.gui.GUI;
import ui.gui.componentes.Pantalla;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.stream.Collectors;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Panel de inicio del entrenador: sus clases, cupos y accesos rápidos. */
public class PantallaInicioEntrenador extends Pantalla implements ISuscriptor {
    public record Acciones(Runnable verClases, Runnable crearClase,
                           Runnable editarClase, Runnable inscribirCliente) {
    }

    private static final DateTimeFormatter FECHA_LARGA =
            DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-ES"));

    private final Entrenador entrenador;
    private final Acciones acciones;
    private final JPanel tarjetas = new JPanel(new GridLayout(0, 4, 10, 10));
    private final JPanel proximas = new JPanel();

    public PantallaInicioEntrenador(Entrenador entrenador, Acciones acciones) {
        this.entrenador = entrenador;
        this.acciones = acciones;

        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        proximas.setLayout(new BoxLayout(proximas, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Hola, " + entrenador.getNombre());
        titulo.setFont(GUI.FUENTE_TITULO);
        anadir(titulo);
        anadir(new JLabel(LocalDate.now().format(FECHA_LARGA)));
        anadir(Box.createVerticalStrut(14));

        anadir(seccion("Mi actividad"));
        anadir(tarjetas);
        anadir(Box.createVerticalStrut(14));

        anadir(seccion("Accesos rápidos"));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        botones.add(boton("Mis clases", acciones.verClases()));
        botones.add(boton("Crear clase", acciones.crearClase()));
        botones.add(boton("Editar clase", acciones.editarClase()));
        botones.add(boton("Inscribir cliente", acciones.inscribirCliente()));
        botones.add(boton("Actualizar", this::actualizar));
        anadir(botones);
        anadir(Box.createVerticalStrut(14));

        anadir(seccion("Próximas clases"));
        anadir(proximas);

        ServicioEntrenador.instancia().suscribir(this);
        ServicioClase.instancia().suscribir(this);

        actualizar();
    }

    private void actualizar() {
        List<Clase> clases = ServicioClase.instancia().getClasesDe(entrenador);
        int inscritos = clases.stream().mapToInt(c -> c.getPersonasInscritas().size()).sum();
        int cuposLibres = clases.stream().mapToInt(Clase::getCupoDisponible).sum();
        LocalDate hoy = LocalDate.now();
        long enCurso = clases.stream()
                .filter(c -> c.getFecha() == null || c.getFecha().equals(hoy))
                .filter(c -> c.estaEnCurso(LocalTime.now()))
                .count();

        tarjetas.removeAll();
        tarjetas.add(tarjeta("Mis clases", String.valueOf(clases.size())));
        tarjetas.add(tarjeta("Inscritos", String.valueOf(inscritos)));
        tarjetas.add(tarjeta("Cupos libres", String.valueOf(cuposLibres)));
        tarjetas.add(tarjeta("En curso ahora", String.valueOf(enCurso)));
        ajustarAltura(tarjetas);

        proximas.removeAll();
        String tipos = entrenador.getTiposClase().stream()
                .map(TipoClase::name).collect(Collectors.joining(", "));
        proximas.add(linea("Tipos de clase: " + (tipos.isEmpty() ? "Sin tipos asignados" : tipos)));

        LocalTime ahora = LocalTime.now();
        List<Clase> siguientes = clases.stream()
                .filter(c -> c.getHoraInicio() != null)
                .filter(c -> c.getFecha() == null || !c.getFecha().isBefore(hoy))
                .filter(c -> c.getFecha() != null || !c.getHoraInicio().isBefore(ahora))
                .sorted(Comparator
                        .comparing(Clase::getFecha, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Clase::getHoraInicio, Comparator.nullsLast(Comparator.naturalOrder())))
                .limit(3).toList();
        if (siguientes.isEmpty()) {
            proximas.add(linea("No hay clases próximas"));
        } else {
            for (Clase c : siguientes)
                proximas.add(linea("• " + (c.getFecha() != null ? c.getFecha() : "Sin fecha")
                        + " · " + c.getHoraInicio() + " · " + c.getNombre()
                        + " · cupo disponible: " + c.getCupoDisponible()));
        }
        ajustarAltura(proximas);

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

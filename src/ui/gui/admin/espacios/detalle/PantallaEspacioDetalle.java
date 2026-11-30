package ui.gui.admin.espacios.detalle;

import Calendario.Horario;
import Espacios.Alberca;
import Espacios.Espacio;
import Espacios.EspacioBox;
import Espacios.EspacioSpinning;
import Espacios.Gimnasio;
import Espacios.SaunaComun;
import Espacios.SaunaIndividual;
import ui.gui.componentes.PantallaCampos;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Vista de detalle de un espacio concreto. Muestra toda la información del
 * {@link Espacio} en filas etiqueta-info de solo lectura. Cada subclase añade
 * los campos específicos de su tipo concreto (ver {@link #agregarCamposEspecificos}).
 * Incluye un botón para volver a la lista y un botón de mantenimiento (sin funcionalidad aún).
 */
public abstract class PantallaEspacioDetalle extends PantallaCampos {
    public static final int ANCHO = 15;
    public static final long MANTENIMIENTO_TIMEOUT_MS = 3000;

    protected final Espacio espacio;
    private final Runnable enVolver;
    private Runnable enEditar = () -> {};

    protected PantallaEspacioDetalle(Espacio espacio, Runnable enVolver) {
        super(ANCHO);
        this.espacio = espacio;
        this.enVolver = enVolver;

        // Información común de Espacio (también presente en la tabla; se muestra completa aquí)
        addFila("Tipo", new JLabel(espacio.getClass().getSimpleName()));
        addFila("Nombre", new JLabel(nullSafe(espacio.getNombreEspacio())));
        addFila("Capacidad", new JLabel(String.valueOf(espacio.getCapacidad())));
        addFila("Estado", new JLabel(espacio.getEstado() != null ? espacio.getEstado().name() : ""));
        addFila("Personas presentes", new JLabel(String.valueOf(espacio.getPersonasPresentes().size())));
        addHorario(espacio.getHorario());

        agregarCamposEspecificos(espacio);

        JButton botonEditar = new JButton("Editar detalles");
        botonEditar.addActionListener(_ -> enEditar.run());
        addFila(botonEditar);

        JButton botonVolver = new JButton("Volver");
        botonVolver.addActionListener(_ -> enVolver.run());
        addFila(botonVolver);

        JButton botonMantenimiento = new JButton("Iniciar mantenimiento");
        botonMantenimiento.addActionListener(_ -> iniciarMantenimiento());
        addFila(botonMantenimiento);
    }

    /**
     * Hook para subclases: añade filas específicas del tipo concreto.
     * Se invoca tras las filas comunes y antes de los botones. Encadenar con {@code super}.
     */
    protected void agregarCamposEspecificos(Espacio espacio) {
    }

    private void addHorario(Horario horario) {
        if (horario == null) {
            addFila("Horario", new JLabel("Sin horario"));
            return;
        }
        addFila("Hora apertura", new JLabel(String.valueOf(horario.getHoraApertura())));
        addFila("Hora cierre", new JLabel(String.valueOf(horario.getHoraCierre())));
        addFila("Fecha", new JLabel(String.valueOf(horario.getFecha())));
        addFila("Clases agendadas", new JLabel(String.valueOf(horario.getClasesAgendadas().size())));
        addFila("Mantenimientos agendados", new JLabel(String.valueOf(horario.getMantenimientosAgendados().size())));
    }

    public static String formatHorario(Horario horario) {
        if (horario == null) return "Sin horario";
        return horario.getHoraApertura() + "–" + horario.getHoraCierre();
    }

    protected static String nullSafe(String s) {
        return s == null ? "" : s;
    }

    /** Lanza un hilo con timeout; al terminar avisa (en el EDT) de que el mantenimiento finalizó. */
    private void iniciarMantenimiento() {
        String nombreEspacio = espacio.getNombreEspacio();
        Thread hilo = new Thread(() -> {
            try {
                Thread.sleep(MANTENIMIENTO_TIMEOUT_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    this,
                    "El mantenimiento ha finalizado para el espacio: " + nombreEspacio,
                    "Mantenimiento",
                    JOptionPane.INFORMATION_MESSAGE
            ));
        });
        hilo.start();
    }

    /** Permite conectar el botón "Editar detalles" con la pantalla de edición. */
    public void setEnEditar(Runnable enEditar) {
        this.enEditar = enEditar != null ? enEditar : () -> {};
    }

    /** Crea la vista de detalle específica para cada espacio concreto. */
    public static PantallaEspacioDetalle crearDetalle(Espacio e, Runnable enVolver) {
        return crearDetalle(e, enVolver, () -> {});
    }

    public static PantallaEspacioDetalle crearDetalle(Espacio e, Runnable enVolver, Runnable enEditar) {
        PantallaEspacioDetalle vista = switch (e) {
            case Alberca a -> new PantallaAlbercaDetalle(a, enVolver);
            case Gimnasio g -> new PantallaGimnasioDetalle(g, enVolver);
            case EspacioBox b -> new PantallaEspacioBoxDetalle(b, enVolver);
            case EspacioSpinning s -> new PantallaEspacioSpinningDetalle(s, enVolver);
            case SaunaComun sc -> new PantallaSaunaComunDetalle(sc, enVolver);
            case SaunaIndividual si -> new PantallaSaunaIndividualDetalle(si, enVolver);
            default -> throw new IllegalArgumentException("Espacio no soportado: " + e.getClass());
        };
        vista.setEnEditar(enEditar);
        return vista;
    }
}

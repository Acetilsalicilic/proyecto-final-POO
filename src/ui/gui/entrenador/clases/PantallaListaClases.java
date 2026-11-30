package ui.gui.entrenador.clases;

import entidades.actividades.Clase;
import entidades.personas.empleados.Entrenador;
import servicios.ServicioClase;
import ui.gui.componentes.ModeloTabla;
import ui.gui.componentes.PantallaLista;

import javax.swing.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class PantallaListaClases extends PantallaLista {
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final String[] nombres = {"Tipo de clase", "Fecha", "Inicio", "Fin", "Cupo", "Inscritos"};

    private final PantallaEditarClase editor;

    public PantallaListaClases(Entrenador entrenador) {
        ModeloTabla<Clase> modelo = new ModeloTabla<>(
                ServicioClase.instancia(),
                (c, col) -> switch (col) {
                    case 0 -> c.getTipoClase() != null ? c.getTipoClase().name() : "Sin tipo";
                    case 1 -> formatoFecha(c.getFecha());
                    case 2 -> formatoHora(c.getHoraInicio());
                    case 3 -> formatoHora(c.getHoraFin());
                    case 4 -> c.getCupoMaximo();
                    case 5 -> c.getPersonasInscritas().size();
                    default -> null;
                },
                c -> c.getEntrenador() == entrenador,
                nombres
        );
        super(new JTable(modelo), true);

        editor = new PantallaEditarClase(() -> cardLayout.show(this, PRINCIPAL));
        addPantallaEditar(editor);
        addEnEditar(obj -> abrirEditor((Clase) obj));
    }

    /** Atajo para el menú principal: abre la primera clase de la lista. */
    public void abrirEditor() {
        if (tabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay clases para editar");
            return;
        }
        tabla.setRowSelectionInterval(0, 0);
        abrirEditor((Clase) ((ModeloTabla<?>) tabla.getModel()).getRow(0));
    }

    private void abrirEditor(Clase clase) {
        if (clase == null)
            return;
        editor.editarClase(clase);
        cardLayout.show(this, EDITAR);
    }

    private static String formatoHora(LocalTime hora) {
        return hora != null ? hora.format(FORMATO_HORA) : "Sin horario";
    }

    private static String formatoFecha(LocalDate fecha) {
        return fecha != null ? fecha.toString() : "Sin fecha";
    }
}

package ui.gui.entrenador.clases;

import entidades.actividades.Clase;
import entidades.actividades.TipoClase;
import entidades.personas.empleados.Entrenador;
import servicios.ServicioClase;
import servicios.ServicioEntrenador;
import ui.gui.componentes.PantallaCampos;

import javax.swing.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/** Alta de clases: el tipo se elige entre los que imparte el entrenador. */
public class PantallaCrearClase extends PantallaCampos {
    private static final String FECHA = "Fecha (AAAA-MM-DD)";
    private static final String INICIO = "Hora de inicio";
    private static final String FIN = "Hora de fin";
    private static final String CUPO = "Cupo máximo";

    private final Entrenador entrenador;
    private final JComboBox<TipoClase> selectorTipo;

    public PantallaCrearClase(Entrenador entrenador) {
        super(15);
        this.entrenador = entrenador;

        selectorTipo = new JComboBox<>(entrenador.getTiposClase().toArray(TipoClase[]::new));
        addFila("Tipo de clase", selectorTipo);
        if (selectorTipo.getItemCount() == 0)
            addFila(new JLabel("Este entrenador todavía no tiene tipos de clase asignados"));

        addCampoTexto(FECHA);
        addFila(new JLabel("Formato de horas: HH:mm (ej. 09:30) · fecha: AAAA-MM-DD"));
        addCampoTexto(INICIO);
        addCampoTexto(FIN);
        addCampoTexto(CUPO);

        addBoton("Crear clase", this::crear);
    }

    private void crear() {
        TipoClase tipoClase = (TipoClase) selectorTipo.getSelectedItem();
        if (tipoClase == null) {
            JOptionPane.showMessageDialog(this, "Error: El entrenador no tiene tipos de clase asignados");
            return;
        }

        int cupo;
        try {
            cupo = Integer.parseInt(getCampoTexto(CUPO).getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Error: El cupo máximo debe ser un número entero");
            return;
        }
        if (cupo <= 0) {
            JOptionPane.showMessageDialog(this, "Error: El cupo máximo debe ser mayor que cero");
            return;
        }

        LocalDate fecha;
        LocalTime horaInicio;
        LocalTime horaFin;
        try {
            fecha = LocalDate.parse(getCampoTexto(FECHA).getText().trim());
            horaInicio = LocalTime.parse(getCampoTexto(INICIO).getText().trim());
            horaFin = LocalTime.parse(getCampoTexto(FIN).getText().trim());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Error: Revisa el formato de horas (HH:mm) y fecha (AAAA-MM-DD)");
            return;
        }
        if (!horaFin.isAfter(horaInicio)) {
            JOptionPane.showMessageDialog(this, "Error: La hora de fin debe ser posterior a la de inicio");
            return;
        }

        Clase nueva = new Clase(tipoClase, cupo, entrenador, horaInicio, horaFin, fecha);

        if (ServicioClase.instancia().existeEmpalme(nueva, entrenador)) {
            JOptionPane.showMessageDialog(this,
                    "Error: La clase se empalma con otra clase del entrenador en esa fecha");
            return;
        }

        ServicioClase.instancia().agregar(nueva);
        entrenador.agregarClase(nueva);
        ServicioEntrenador.instancia().notificarTodos();

        JOptionPane.showMessageDialog(this, "Clase creada exitosamente");
    }
}

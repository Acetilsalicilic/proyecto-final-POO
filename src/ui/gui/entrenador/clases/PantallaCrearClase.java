package ui.gui.entrenador.clases;

import entidades.actividades.Clase;
import entidades.actividades.TipoClase;
import entidades.personas.empleados.Entrenador;
import servicios.ServicioClase;
import servicios.ServicioEntrenador;
import ui.gui.componentes.PantallaCampos;

import javax.swing.*;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class PantallaCrearClase extends PantallaCampos {
    private final Entrenador entrenador;

    public PantallaCrearClase(Entrenador entrenador) {
        super(15);
        this.entrenador = entrenador;

        TipoClase tipo = entrenador.getTipoClase();
        addFila("Tipo de clase", new JLabel(tipo != null ? tipo.name() : "Sin tipo"));
        addFila(new JLabel("Formato de horas: HH:mm (ej. 09:30)"));
        addCampoTexto("Hora de inicio");
        addCampoTexto("Hora de fin");
        addCampoTexto("Cupo máximo");

        addBoton("Crear clase", () -> {
            TipoClase tipoClase = entrenador.getTipoClase();

            if (tipoClase == null) {
                JOptionPane.showMessageDialog(this, "Error: El entrenador no tiene un tipo de clase asignado");
                return;
            }

            int cupo;
            try {
                cupo = Integer.parseInt(getCampoTexto("Cupo máximo").getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Error: El cupo máximo debe ser un número entero");
                return;
            }

            if (cupo <= 0) {
                JOptionPane.showMessageDialog(this, "Error: El cupo máximo debe ser mayor que cero");
                return;
            }

            LocalTime horaInicio;
            LocalTime horaFin;
            try {
                horaInicio = LocalTime.parse(getCampoTexto("Hora de inicio").getText().trim());
                horaFin = LocalTime.parse(getCampoTexto("Hora de fin").getText().trim());
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, "Error: Las horas deben tener el formato HH:mm (ej. 09:30)");
                return;
            }

            if (!horaFin.isAfter(horaInicio)) {
                JOptionPane.showMessageDialog(this, "Error: La hora de fin debe ser posterior a la de inicio");
                return;
            }

            Clase nueva = new Clase(tipoClase, cupo, entrenador, horaInicio, horaFin);

            if (ServicioClase.instancia().existeEmpalme(nueva, entrenador)) {
                JOptionPane.showMessageDialog(this,
                        "Error: La clase se empalma con otra clase del entrenador");
                return;
            }

            ServicioClase.instancia().agregar(nueva);
            entrenador.agregarClase(nueva);
            ServicioEntrenador.instancia().notificarTodos();

            JOptionPane.showMessageDialog(this, "Clase creada exitosamente");
        });
    }
}

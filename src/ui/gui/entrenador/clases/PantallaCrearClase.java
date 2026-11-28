package ui.gui.entrenador.clases;

import entidades.actividades.Clase;
import entidades.actividades.TipoClase;
import entidades.personas.empleados.Entrenador;
import servicios.ServicioClase;
import servicios.ServicioEntrenador;
import ui.gui.componentes.PantallaCampos;

import javax.swing.*;

public class PantallaCrearClase extends PantallaCampos {
    private final Entrenador entrenador;

    public PantallaCrearClase(Entrenador entrenador) {
        super(15);
        this.entrenador = entrenador;

        TipoClase tipo = entrenador.getTipoClase();
        addFila("Tipo de clase", new JLabel(tipo != null ? tipo.name() : "Sin tipo"));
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

            Clase nueva = new Clase(tipoClase, cupo, entrenador);

            ServicioClase.instancia().agregar(nueva);
            entrenador.agregarClase(nueva);
            ServicioEntrenador.instancia().notificarTodos();

            JOptionPane.showMessageDialog(this, "Clase creada exitosamente");
        });
    }
}

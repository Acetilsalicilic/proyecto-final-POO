package ui.gui.admin.entrenadores;

import entidades.actividades.TipoClase;
import entidades.personas.empleados.Entrenador;
import servicios.ServicioEntrenador;
import ui.gui.componentes.PantallaCampos;

import javax.swing.*;

public class PantallaCrearEntrenador extends PantallaCampos {
    private final JComboBox<TipoClase> selectorTipoClase;

    public PantallaCrearEntrenador(int ancho) {
        super(ancho);

        addCampoTexto("Nombre");
        selectorTipoClase = new JComboBox<>(TipoClase.values());
        addFila("Tipo de clase", selectorTipoClase);

        addBoton("Registrar entrenador", () -> {
            String nombre = getCampoTexto("Nombre").getText().trim();

            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: El nombre no puede estar vacío");
                return;
            }

            TipoClase tipoClase = (TipoClase) selectorTipoClase.getSelectedItem();
            if (tipoClase == null) {
                JOptionPane.showMessageDialog(this, "Error: No se ha seleccionado un tipo de clase");
                return;
            }

            Entrenador nuevo = new Entrenador(nombre, tipoClase);

            ServicioEntrenador.instancia().agregar(nuevo);
            JOptionPane.showMessageDialog(this, "Entrenador registrado exitosamente");
        });
    }
}

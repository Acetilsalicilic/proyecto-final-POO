package ui.gui.admin.entrenadores;

import entidades.actividades.TipoClase;
import entidades.personas.empleados.Entrenador;
import servicios.ServicioEntrenador;
import ui.gui.componentes.PantallaCampos;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Formulario heredado: mantiene el alta directa permitiendo varios tipos. */
public class PantallaCrearEntrenador extends PantallaCampos {
    private final List<JCheckBox> tiposClase = new ArrayList<>();

    public PantallaCrearEntrenador(int ancho) {
        super(ancho);

        addCampoTexto("Nombre");
        JPanel panelTipos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTipos.add(new JLabel("Tipos de clase que imparte:"));
        for (TipoClase tipo : TipoClase.values()) {
            JCheckBox check = new JCheckBox(tipo.name());
            check.putClientProperty("tipoClase", tipo);
            tiposClase.add(check);
            panelTipos.add(check);
        }
        addFila(panelTipos);

        addBoton("Registrar entrenador", () -> {
            String nombre = getCampoTexto("Nombre").getText().trim();

            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: El nombre no puede estar vacío");
                return;
            }

            List<TipoClase> seleccionados = new ArrayList<>();
            for (JCheckBox check : tiposClase) {
                if (check.isSelected())
                    seleccionados.add((TipoClase) check.getClientProperty("tipoClase"));
            }
            if (seleccionados.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: Selecciona al menos un tipo de clase");
                return;
            }

            ServicioEntrenador.instancia().agregar(new Entrenador(nombre, seleccionados));
            JOptionPane.showMessageDialog(this, "Entrenador registrado exitosamente");
        });
    }
}

package ui.gui.admin.entrenadores;

import entidades.personas.empleados.Entrenador;
import ui.gui.admin.empleados.PantallaListaEmpleados;
import ui.gui.componentes.Submenu;

import javax.swing.*;
import java.awt.*;

/** Vista filtrada de entrenadores; el alta se hace en el formulario común de empleados. */
public class SubmenuEntrenadores extends Submenu {
    public SubmenuEntrenadores() {
        this(() -> {});
    }

    public SubmenuEntrenadores(Runnable registrarEntrenador) {
        tabs.addTab("Lista entrenadores", new PantallaListaEmpleados(e -> e instanceof Entrenador));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton boton = new JButton("Registrar entrenador");
        boton.addActionListener(_ -> registrarEntrenador.run());
        barra.add(boton);
        add(barra, BorderLayout.NORTH);
    }
}

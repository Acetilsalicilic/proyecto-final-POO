package ui.gui.admin.coaches;

import entidades.personas.empleados.Coach;
import ui.gui.admin.empleados.PantallaListaEmpleados;
import ui.gui.componentes.Submenu;

import javax.swing.*;
import java.awt.*;

/** Vista filtrada de coaches; el alta se hace en el formulario común de empleados. */
public class SubmenuCoach extends Submenu {
    public SubmenuCoach() {
        this(() -> {});
    }

    public SubmenuCoach(Runnable registrarCoach) {
        tabs.addTab("Lista coaches", new PantallaListaEmpleados(e -> e instanceof Coach));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton boton = new JButton("Registrar coach");
        boton.addActionListener(_ -> registrarCoach.run());
        barra.add(boton);
        add(barra, BorderLayout.NORTH);
    }
}

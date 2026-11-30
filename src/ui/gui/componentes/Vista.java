package ui.gui.componentes;

import entidades.personas.Persona;

import javax.swing.*;
import java.awt.*;

public abstract class Vista extends JPanel {
    protected JPanel container = new JPanel();
    protected JTabbedPane tabs = new JTabbedPane();
    protected Persona persona;

    public Vista(String tipoVista, Persona persona) {
        this(tipoVista, persona, () -> {});
    }

    public Vista(String tipoVista, Persona persona, Runnable enCerrarSesion) {
        this.persona = persona;
        setLayout(new BorderLayout());

        container.setLayout(new BorderLayout());

        container.add(new JLabel("Vista "+tipoVista), BorderLayout.NORTH);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.add(new JLabel("Usuario: "+persona.getNombre()));

        JButton botonCerrarSesion = new JButton("Cerrar sesión");
        botonCerrarSesion.addActionListener(_ -> enCerrarSesion.run());
        pie.add(botonCerrarSesion);

        container.add(pie, BorderLayout.SOUTH);
        container.add(tabs, BorderLayout.CENTER);

        add(container, BorderLayout.CENTER);
    }
}

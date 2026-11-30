package ui.gui.componentes;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class PantallaLista extends Pantalla {
    protected static final String EDITAR = "editar";

    protected JButton botonEditar;
    protected PantallaCampos pantallaEditar;
    protected JTable tabla;

    public PantallaLista(JTable tabla, boolean boton) {
        this.tabla = tabla;

        JScrollPane scrollTabla = new JScrollPane(tabla);
        addComponente(scrollTabla);

        // Añadir botones de editar y eliminar
        if (boton) {
            JPanel botones = new JPanel(new FlowLayout());
            botonEditar = new JButton("Editar");
            botones.add(botonEditar);

            addComponente(botonEditar);
        }
    }
    public PantallaLista(JTable tabla) {
        this(tabla, true);
    }
    public void addPantallaEditar(PantallaCampos pantallaEditar) {
        this.pantallaEditar = pantallaEditar;
        addCard(pantallaEditar, EDITAR);
    }
    public void addEnEditar(Consumer<Object> enEditar) {
        if (botonEditar == null)
            return;

        botonEditar.addActionListener(_ -> {
            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                JOptionPane.showMessageDialog(this, "Selecciona un elemento de la lista primero");
                return;
            }

            var modelo = (ModeloTabla<?>) tabla.getModel();
            enEditar.accept(modelo.getRow(fila));
        });
    }
}

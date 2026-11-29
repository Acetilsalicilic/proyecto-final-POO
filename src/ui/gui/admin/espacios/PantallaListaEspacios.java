package ui.gui.admin.espacios;

import Espacios.Espacio;
import servicios.ServicioEspacios;
import ui.gui.admin.espacios.detalle.PantallaEspacioDetalle;
import ui.gui.componentes.ModeloTabla;
import ui.gui.componentes.PantallaLista;

import javax.swing.*;

public class PantallaListaEspacios extends PantallaLista {
    private static final String[] nombres = {"Nombre", "Capacidad", "Estado", "Personas presentes", "Horario"};
    private static final String DETALLE = "detalle";

    private final JComboBox<Espacio> comboEspacios = new JComboBox<>();
    private PantallaEspacioDetalle detalleActual;

    public PantallaListaEspacios() {
        ModeloTabla<Espacio> modelo = new ModeloTabla<>(
                ServicioEspacios.instancia(),
                (e, col) -> switch (col) {
                    case 0 -> e.getNombreEspacio();
                    case 1 -> e.getCapacidad();
                    case 2 -> e.getEstado() != null ? e.getEstado().name() : "";
                    case 3 -> e.getPersonasPresentes().size();
                    case 4 -> PantallaEspacioDetalle.formatHorario(e.getHorario());
                    default -> null;
                },
                nombres
        );
        super(new JTable(modelo), false);

        // Selector de espacio + botón para ver el detalle específico
        comboEspacios.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel l = new JLabel(value != null ? value.getNombreEspacio() : "");
            if (isSelected) {
                l.setOpaque(true);
                l.setBackground(list.getSelectionBackground());
                l.setForeground(list.getSelectionForeground());
            }
            return l;
        });

        JButton botonVerDetalles = new JButton("Ver detalles");
        botonVerDetalles.addActionListener(_ -> abrirDetalle());

        JPanel panelSeleccion = new JPanel();
        panelSeleccion.add(comboEspacios);
        panelSeleccion.add(botonVerDetalles);
        addComponente(panelSeleccion);

        // Refrescar combo (todos los espacios concretos) cuando cambia el servicio
        rellenarCombo();
        ServicioEspacios.instancia().suscribir(this::rellenarCombo);
    }

    private void rellenarCombo() {
        Espacio seleccionado = (Espacio) comboEspacios.getSelectedItem();
        comboEspacios.removeAllItems();
        for (Espacio e : ServicioEspacios.instancia().getTodos()) {
            comboEspacios.addItem(e); // todos los espacios concretos, sin filtrar
        }
        if (seleccionado != null && ServicioEspacios.instancia().getTodos().contains(seleccionado)) {
            comboEspacios.setSelectedItem(seleccionado);
        }
    }

    private void abrirDetalle() {
        Espacio seleccionado = (Espacio) comboEspacios.getSelectedItem();
        if (seleccionado == null) return;

        if (detalleActual != null) {
            remove(detalleActual);
        }
        detalleActual = PantallaEspacioDetalle.crearDetalle(seleccionado, () -> cardLayout.show(this, PRINCIPAL));
        addCard(detalleActual, DETALLE);
        cardLayout.show(this, DETALLE);
        revalidate();
        repaint();
    }
}

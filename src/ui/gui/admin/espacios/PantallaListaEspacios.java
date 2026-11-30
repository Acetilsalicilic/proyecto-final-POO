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
    private PantallaEditarEspacio editor;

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

        // Selector de espacio + acciones sobre el espacio elegido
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

        JButton botonEditar = new JButton("Editar detalles");
        botonEditar.addActionListener(_ -> abrirEditor());

        JPanel panelSeleccion = new JPanel();
        panelSeleccion.add(comboEspacios);
        panelSeleccion.add(botonVerDetalles);
        panelSeleccion.add(botonEditar);
        addComponente(panelSeleccion);

        editor = new PantallaEditarEspacio(() -> cardLayout.show(this, PRINCIPAL));
        addCard(editor, EDITAR);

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

    private Espacio seleccionado() {
        return (Espacio) comboEspacios.getSelectedItem();
    }

    private void abrirDetalle() {
        Espacio seleccionado = seleccionado();
        if (seleccionado == null) return;

        if (detalleActual != null) {
            remove(detalleActual);
        }
        detalleActual = PantallaEspacioDetalle.crearDetalle(
                seleccionado,
                () -> cardLayout.show(this, PRINCIPAL),
                this::abrirEditor);
        addCard(detalleActual, DETALLE);
        cardLayout.show(this, DETALLE);
        revalidate();
        repaint();
    }

    /** Abre directamente el formulario de edición del espacio seleccionado. */
    public void abrirEditor() {
        Espacio seleccionado = seleccionado();
        if (seleccionado == null) return;

        editor.editarEspacio(seleccionado);
        cardLayout.show(this, EDITAR);
    }
}

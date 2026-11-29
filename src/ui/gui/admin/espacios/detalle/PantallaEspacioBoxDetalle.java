package ui.gui.admin.espacios.detalle;

import Espacios.Espacio;
import Espacios.EspacioBox;

import javax.swing.JLabel;

public class PantallaEspacioBoxDetalle extends PantallaSalasEspecialesDetalle {
    public PantallaEspacioBoxDetalle(EspacioBox espacio, Runnable enVolver) {
        super(espacio, enVolver);
    }

    @Override
    protected void agregarCamposEspecificos(Espacio espacio) {
        super.agregarCamposEspecificos(espacio);
        if (espacio instanceof EspacioBox b) {
            addFila("Ring disponible", new JLabel(b.getRingDisponible() ? "Sí" : "No"));
        }
    }
}

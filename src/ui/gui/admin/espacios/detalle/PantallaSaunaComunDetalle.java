package ui.gui.admin.espacios.detalle;

import Espacios.Espacio;
import Espacios.SaunaComun;

import javax.swing.JLabel;

public class PantallaSaunaComunDetalle extends PantallaSaunaDetalle {
    public PantallaSaunaComunDetalle(SaunaComun espacio, Runnable enVolver) {
        super(espacio, enVolver);
    }

    @Override
    protected void agregarCamposEspecificos(Espacio espacio) {
        super.agregarCamposEspecificos(espacio);
        if (espacio instanceof SaunaComun sc) {
            addFila("ID sauna", new JLabel(String.valueOf(sc.getId())));
        }
    }
}

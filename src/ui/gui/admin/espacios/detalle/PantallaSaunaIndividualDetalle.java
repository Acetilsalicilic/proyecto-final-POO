package ui.gui.admin.espacios.detalle;

import Espacios.Espacio;
import Espacios.SaunaIndividual;

import javax.swing.JLabel;

public class PantallaSaunaIndividualDetalle extends PantallaSaunaDetalle {
    public PantallaSaunaIndividualDetalle(SaunaIndividual espacio, Runnable enVolver) {
        super(espacio, enVolver);
    }

    @Override
    protected void agregarCamposEspecificos(Espacio espacio) {
        super.agregarCamposEspecificos(espacio);
        if (espacio instanceof SaunaIndividual si) {
            addFila("ID sauna", new JLabel(String.valueOf(si.getId())));
        }
    }
}

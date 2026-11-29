package ui.gui.admin.espacios.detalle;

import Espacios.Alberca;
import Espacios.Espacio;

import javax.swing.JLabel;

public class PantallaAlbercaDetalle extends PantallaEspacioDetalle {
    public PantallaAlbercaDetalle(Alberca espacio, Runnable enVolver) {
        super(espacio, enVolver);
    }

    @Override
    protected void agregarCamposEspecificos(Espacio espacio) {
        super.agregarCamposEspecificos(espacio);
        if (espacio instanceof Alberca a) {
            addFila("Temperatura del agua", new JLabel(String.valueOf(a.getTemperaturaAgua())));
        }
    }
}

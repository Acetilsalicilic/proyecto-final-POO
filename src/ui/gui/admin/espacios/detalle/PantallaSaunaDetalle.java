package ui.gui.admin.espacios.detalle;

import Espacios.Espacio;
import Espacios.Sauna;

import javax.swing.JLabel;

/** Intermedio que refleja {@link Sauna}: añade información de temperatura. */
public abstract class PantallaSaunaDetalle extends PantallaEspacioDetalle {
    protected PantallaSaunaDetalle(Sauna espacio, Runnable enVolver) {
        super(espacio, enVolver);
    }

    @Override
    protected void agregarCamposEspecificos(Espacio espacio) {
        super.agregarCamposEspecificos(espacio);
        if (espacio instanceof Sauna s) {
            addFila("Temperatura actual", new JLabel(String.valueOf(s.getTemperaturaActual())));
            addFila("Temperatura máxima", new JLabel(String.valueOf(Sauna.getTemperaturaMaxima())));
            addFila("Tiempo máximo", new JLabel(String.valueOf(Sauna.getTiempoMax())));
        }
    }
}

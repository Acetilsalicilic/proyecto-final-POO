package ui.gui.admin.espacios.detalle;

import Espacios.Espacio;
import Espacios.SalasEspeciales;

import javax.swing.JLabel;

/** Intermedio que refleja {@link SalasEspeciales}: añade el coach asignado. */
public abstract class PantallaSalasEspecialesDetalle extends PantallaEspacioDetalle {
    protected PantallaSalasEspecialesDetalle(SalasEspeciales espacio, Runnable enVolver) {
        super(espacio, enVolver);
    }

    @Override
    protected void agregarCamposEspecificos(Espacio espacio) {
        super.agregarCamposEspecificos(espacio);
        if (espacio instanceof SalasEspeciales s) {
            var coach = s.getCoachAsignado();
            addFila("Coach asignado", new JLabel(coach != null ? coach.getNombre() : "Sin coach asignado"));
        }
    }
}

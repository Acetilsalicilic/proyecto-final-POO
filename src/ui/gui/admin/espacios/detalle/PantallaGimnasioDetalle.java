package ui.gui.admin.espacios.detalle;

import Espacios.Espacio;
import Espacios.Gimnasio;

import javax.swing.JLabel;

public class PantallaGimnasioDetalle extends PantallaEspacioDetalle {
    public PantallaGimnasioDetalle(Gimnasio espacio, Runnable enVolver) {
        super(espacio, enVolver);
    }

    @Override
    protected void agregarCamposEspecificos(Espacio espacio) {
        super.agregarCamposEspecificos(espacio);
        if (espacio instanceof Gimnasio g) {
            // Cantidades, sin nombres individuales
            addFila("Áreas disponibles", new JLabel(String.valueOf(g.getAreasDisponibles().size())));
            addFila("Entrenadores en turno", new JLabel(String.valueOf(g.getEntrenadoresEnTurno().size())));
        }
    }
}

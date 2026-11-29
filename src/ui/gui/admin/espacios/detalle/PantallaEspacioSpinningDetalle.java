package ui.gui.admin.espacios.detalle;

import Espacios.Espacio;
import Espacios.EspacioSpinning;

import javax.swing.JLabel;

public class PantallaEspacioSpinningDetalle extends PantallaSalasEspecialesDetalle {
    public PantallaEspacioSpinningDetalle(EspacioSpinning espacio, Runnable enVolver) {
        super(espacio, enVolver);
    }

    @Override
    protected void agregarCamposEspecificos(Espacio espacio) {
        super.agregarCamposEspecificos(espacio);
        if (espacio instanceof EspacioSpinning s) {
            addFila("Número de bicicletas", new JLabel(String.valueOf(s.getNumeroBicicletas())));
            addFila("Bicicletas ocupadas", new JLabel(String.valueOf(s.getBicicletasOcupadas())));
            addFila("Bicicletas disponibles", new JLabel(String.valueOf(s.getBicicletasDisponibles())));
        }
    }
}
